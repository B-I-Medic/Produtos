package com.medic.web.controller.forecast;

import com.medic.web.repository.forecast.NovoForecastRepository;
import com.medic.web.dto.forecast.NovoForecastDTO.Empresa;
import com.medic.web.dto.forecast.NovoForecastDTO.Grupo;
import com.medic.web.dto.forecast.NovoForecastDTO.Indicadores;
import com.medic.web.dto.forecast.NovoForecastDTO.AprovadoDia;
import com.medic.web.dto.forecast.NovoForecastDTO.Carga;
import com.medic.web.dto.forecast.NovoForecastDTO;
import com.medic.web.dto.forecast.NovoForecastDTO.Produto;
import com.medic.web.dto.pagina.PaginaResponseDTO;
import io.r2dbc.postgresql.PostgresqlConnectionConfiguration;
import io.r2dbc.postgresql.PostgresqlConnectionFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "PRODUTOS_FORECAST_TEST_DB_PASSWORD", matches = ".+")
class NovoForecastPostgresTest {
    private final DatabaseClient banco = DatabaseClient.create(new PostgresqlConnectionFactory(
        PostgresqlConnectionConfiguration.builder().host("127.0.0.1").port(5432).database("produto")
            .username("app-web-dev").password(System.getenv("PRODUTOS_FORECAST_TEST_DB_PASSWORD")).build()));
    private final WebTestClient http = WebTestClient.bindToController(new NovoForecastController(new NovoForecastRepository(banco)))
        .configureClient().responseTimeout(Duration.ofSeconds(15)).build();

    @Test
    void paginaSubtotaisComFiltroGlobalEExpandeMantendoOsIndicadores() {
        var produto = banco.sql("""
            SELECT codigo_produto FROM novo_forecast_item_atual
            GROUP BY codigo_produto HAVING count(DISTINCT cod_ibge) > 1
            ORDER BY codigo_produto LIMIT 1
            """).mapValue(String.class).one().block(Duration.ofSeconds(10));
        assertThat(produto).isNotBlank();

        var pagina = http.get().uri(uri -> uri.path("/forecast/v2/municipios-anvisa")
                .queryParam("codigoProduto", produto).queryParam("tamanhoPagina", 1)
                .queryParam("ordenarPor", "NECESSIDADE").queryParam("direcaoOrdenacao", "DESC").build())
            .exchange().expectStatus().isOk().expectBody(new ParameterizedTypeReference<PaginaResponseDTO<Grupo>>() {})
            .returnResult().getResponseBody();
        assertThat(pagina.quantidadeRegistros()).isGreaterThan(1);
        assertThat(pagina.pagina()).hasSize(1);
        var grupo = pagina.pagina().getFirst();

        var empresas = http.get().uri(uri -> uri.path("/forecast/v2/empresas")
                .queryParam("codigoIbge", grupo.codigoIbge()).queryParam("anvisaGrupo", grupo.anvisaChave())
                .queryParam("unidadeGrupo", grupo.unidadeChave())
                .queryParam("codigoProduto", produto).build())
            .exchange().expectStatus().isOk().expectBodyList(Empresa.class).returnResult().getResponseBody();
        assertThat(empresas).isNotEmpty();
        var soma = empresas.stream().map(Empresa::necessidade).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(soma).isEqualByComparingTo(grupo.necessidade());

        var empresa = empresas.getFirst();
        var produtos = http.get().uri(uri -> uri.path("/forecast/v2/produtos")
                .queryParam("codigoIbge", grupo.codigoIbge()).queryParam("anvisaGrupo", grupo.anvisaChave())
                .queryParam("unidadeGrupo", grupo.unidadeChave()).queryParam("cnpjEmpresa", empresa.cnpj())
                .queryParam("empresa", "00000000000000").queryParam("codigoProduto", produto).build())
            .exchange().expectStatus().isOk().expectBodyList(Produto.class).returnResult().getResponseBody();
        assertThat(produtos).singleElement().satisfies(item -> {
            assertThat(item.codigoProduto()).isEqualTo(produto);
            assertThat(item.necessidade()).isEqualByComparingTo(empresa.necessidade());
        });
    }

    @Test
    void detalhaConsumoEAprovadosDosSeteDiasDaCarga() {
        var item = banco.sql("""
            SELECT i.cod_ibge, i.anvisa, i.unidade_estoque, i.cnpj_titular, i.codigo_produto
            FROM novo_forecast_item_atual i
            ORDER BY EXISTS (
                SELECT 1 FROM novo_forecast_aprovado_dia a
                JOIN novo_forecast_demanda_carga c ON c.id = a.carga_id AND c.publicada
                JOIN novo_estoque_empresa_origem e ON e.fonte = 'UFX' AND e.codigo_empresa = a.codigo_empresa
                WHERE e.cnpj_titular = i.cnpj_titular AND a.cod_ibge = i.cod_ibge AND a.codigo_produto = i.codigo_produto
                    AND a.data_prevista < c.data_referencia + 7
            ) DESC, i.demanda DESC LIMIT 1
            """).fetch().one().block(Duration.ofSeconds(10));
        assertThat(item).isNotEmpty();
        var detalhe = http.get().uri(uri -> uri.path("/forecast/v2/produtos/indicadores")
                .queryParam("codigoIbge", item.get("cod_ibge")).queryParam("cnpjEmpresa", item.get("cnpj_titular"))
                .queryParam("codigoProduto", item.get("codigo_produto"))
                .queryParam("anvisaGrupo", Objects.toString(item.get("anvisa"), NovoForecastDTO.SEM_ANVISA))
                .queryParam("unidadeGrupo", Objects.toString(item.get("unidade_estoque"), NovoForecastDTO.SEM_UNIDADE)).build())
            .exchange().expectStatus().isOk().expectBody(Indicadores.class).returnResult().getResponseBody();
        assertThat(detalhe.consumo()).hasSize(3);
        assertThat(detalhe.consumo().getFirst().inicio()).isEqualTo(detalhe.dataReferencia().minusDays(90));
        assertThat(detalhe.consumo().getLast().fim()).isEqualTo(detalhe.dataReferencia().minusDays(1));
        assertThat(detalhe.tendenciaPorBloco()).isEqualByComparingTo(detalhe.consumo().getLast().quantidade()
            .subtract(detalhe.consumo().getFirst().quantidade()).divide(BigDecimal.valueOf(2)));
        assertThat(detalhe.aprovados7Dias()).isEqualByComparingTo(detalhe.agenda7Dias().stream()
            .map(AprovadoDia::quantidade).reduce(BigDecimal.ZERO, BigDecimal::add));
        assertThat(detalhe.agenda7Dias()).allMatch(dia -> !dia.data().isBefore(detalhe.dataReferencia())
            && dia.data().isBefore(detalhe.dataReferencia().plusDays(7)));
    }

    @Test
    void informaAsOitoCargasDoForecast() {
        var cargas = http.get().uri("/forecast/v2/cargas").exchange().expectStatus().isOk()
            .expectBodyList(Carga.class).returnResult().getResponseBody();
        assertThat(cargas).hasSize(8);
        assertThat(cargas).anyMatch(c -> c.fonte().equals("UFX") && c.consulta().equals("DEMANDA"));
        assertThat(cargas).anyMatch(c -> c.fonte().equals("S00") && c.consulta().equals("SEGREGADO"));
    }

    @Test
    void mantemTotalEmPaginaForaDoIntervaloEPermiteFiltrarSemAnvisa() {
        http.get().uri("/forecast/v2/municipios-anvisa?anvisa=SEM_ANVISA&numeroPagina=1000000")
            .exchange().expectStatus().isOk().expectBody()
            .jsonPath("$.quantidadeRegistros").value(total -> assertThat((Integer) total).isPositive())
            .jsonPath("$.pagina.length()").isEqualTo(0);

        http.get().uri("/forecast/v2/municipios-anvisa?anvisa=SEM_ANVISA&tamanhoPagina=1")
            .exchange().expectStatus().isOk().expectBody()
            .jsonPath("$.pagina[0].anvisaChave").isEqualTo("SEM_ANVISA");
        http.get().uri("/forecast/v2/municipios-anvisa?anvisa=COM_ANVISA&tamanhoPagina=1")
            .exchange().expectStatus().isOk().expectBody()
            .jsonPath("$.pagina[0].anvisa").isNotEmpty();
        http.get().uri("/forecast/v2/municipios-anvisa?numeroPagina=0")
            .exchange().expectStatus().isBadRequest();
    }
}
