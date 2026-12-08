package com.medic.web.controller.forecast;

import com.medic.web.dto.forecast.RealocacaoDTO.*;
import com.medic.web.exception.type.NotFoundException;
import com.medic.web.model.usuario.UsuarioModel;
import com.medic.web.repository.forecast.RealocacaoRelatorioRepository;
import com.medic.web.repository.forecast.RealocacaoRepository;
import com.medic.web.service.auth.JwtService;
import com.medic.web.service.forecast.RealocacaoService;
import io.r2dbc.postgresql.PostgresqlConnectionConfiguration;
import io.r2dbc.postgresql.PostgresqlConnectionFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.r2dbc.core.DatabaseClient;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "PRODUTOS_FORECAST_TEST_DB_PASSWORD", matches = ".+")
class RealocacaoPostgresTest {
    private static final Duration TEMPO = Duration.ofSeconds(10);
    private final DatabaseClient banco = DatabaseClient.create(new PostgresqlConnectionFactory(
        PostgresqlConnectionConfiguration.builder().host("127.0.0.1").port(5432).database("produto")
            .username("app-web-dev").password(System.getenv("PRODUTOS_FORECAST_TEST_DB_PASSWORD")).build()));
    private final JwtService jwt = new JwtService();
    private final JsonMapper json = JsonMapper.builder().build();
    private final RealocacaoService service = new RealocacaoService(new RealocacaoRepository(banco), jwt, json);
    private final RealocacaoRelatorioRepository relatorios = new RealocacaoRelatorioRepository(banco, json);

    @Test
    void buscaEstoqueMesmoComFaltaESomenteSobraQuandoSolicitado() {
        var chave = banco.sql("""
            SELECT d.cod_ibge, d.cnpj_titular, d.codigo_produto, d.anvisa, d.unidade_estoque
            FROM novo_forecast_item_atual d
            WHERE d.necessidade < 0 AND EXISTS (
                SELECT 1 FROM novo_forecast_item_atual o
                WHERE o.codigo_produto = d.codigo_produto AND o.anvisa = d.anvisa
                  AND o.unidade_estoque = d.unidade_estoque AND o.estoque_total >= 1 AND o.necessidade <= 0
                  AND (o.cod_ibge, o.cnpj_titular) <> (d.cod_ibge, d.cnpj_titular)
            ) LIMIT 1
            """).map((r, meta) -> new Chave(r.get("cod_ibge", String.class), r.get("cnpj_titular", String.class),
                r.get("codigo_produto", String.class), r.get("anvisa", String.class), r.get("unidade_estoque", String.class)))
            .one().block(TEMPO);
        assertThat(chave).isNotNull();
        var autor = UUID.randomUUID();
        var todas = service.buscar(autor, chave, Produto.MESMO_CODIGO, Local.TODOS, Local.TODOS,
            Disponibilidade.COM_ESTOQUE).block(TEMPO);
        assertThat(todas.origens()).anyMatch(o -> o.posicao().necessidade().signum() <= 0)
            .allMatch(o -> !o.posicao().chave().equals(chave) && o.posicao().estoque().signum() > 0);
        var comSobra = service.buscar(autor, chave, Produto.MESMO_CODIGO, Local.TODOS, Local.TODOS,
            Disponibilidade.SOMENTE_COM_SOBRA).block(TEMPO);
        assertThat(comSobra.origens()).allMatch(o -> o.posicao().necessidade().signum() > 0);
    }

    @Test
    void limitaQuantidadesEGuardaRelatorioPrivadoSemModificarForecast() {
        var usuarios = banco.sql("SELECT id, nome FROM usuario ORDER BY id LIMIT 2").map((row, meta) -> {
            var usuario = new UsuarioModel();
            usuario.setId(row.get("id", UUID.class));
            usuario.setNome(row.get("nome", String.class));
            return usuario;
        }).all().collectList().block(TEMPO);
        assertThat(usuarios).hasSize(2);
        var autor = usuarios.getFirst();
        var outro = usuarios.getLast().getId();
        var origem = posicao("3550308", "20", "25");
        var destino = posicao("3304557", "0", "13.8");
        var segundo = posicao("5300108", "0", "12");
        var primeiroItem = item(autor.getId(), origem, destino, "14");
        var segundoItem = item(autor.getId(), origem, segundo, "6");
        var simulacao = service.simular(autor.getId(), List.of(primeiroItem, segundoItem));
        assertThat(simulacao.origens().getFirst().quantidadeRestante()).isZero();
        assertThat(simulacao.origens().getFirst().necessidadeSimulada()).isEqualByComparingTo("-25");
        assertThat(simulacao.destinos().getFirst().necessidadeSimulada()).isEqualByComparingTo("0.2");
        assertThatThrownBy(() -> service.simular(autor.getId(),
            List.of(primeiroItem, item(autor.getId(), origem, segundo, "7")))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.simular(autor.getId(),
            List.of(item(autor.getId(), origem, destino, "15")))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.simular(autor.getId(),
            List.of(item(autor.getId(), origem, destino, "1.5")))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.simular(outro, List.of(primeiroItem))).isInstanceOf(IllegalArgumentException.class);

        var antes = forecast();
        var relatorio = relatorios.salvar(autor, "Validação local", simulacao).block(TEMPO);
        var id = relatorio.resumo().id();
        try {
            assertThat(relatorio.resumo().criadoEm()).isNotNull();
            assertThat(relatorios.abrir(autor.getId(), id).block(TEMPO).simulacao().linhas()).hasSize(2);
            assertThat(relatorios.listar(autor.getId(), 1, 100).collectList().block(TEMPO))
                .anyMatch(r -> r.id().equals(id));
            assertThat(relatorios.listar(outro, 1, 100).collectList().block(TEMPO)).noneMatch(r -> r.id().equals(id));
            assertThatThrownBy(() -> relatorios.abrir(outro, id).block(TEMPO)).isInstanceOf(NotFoundException.class);
            assertThatThrownBy(() -> relatorios.excluir(outro, id).block(TEMPO)).isInstanceOf(NotFoundException.class);
            assertThat(relatorios.abrir(autor.getId(), id).block(TEMPO)).isNotNull();
            relatorios.excluir(autor.getId(), id).block(TEMPO);
            assertThatThrownBy(() -> relatorios.abrir(autor.getId(), id).block(TEMPO)).isInstanceOf(NotFoundException.class);
            assertThatThrownBy(() -> relatorios.excluir(autor.getId(), id).block(TEMPO)).isInstanceOf(NotFoundException.class);
            assertThat(forecast()).isEqualByComparingTo(antes);
        } finally {
            banco.sql("DELETE FROM novo_forecast_realocacao WHERE id = :id")
                .bind("id", id).fetch().rowsUpdated().block(TEMPO);
        }
    }

    private BigDecimal forecast() {
        return banco.sql("SELECT sum(necessidade) FROM novo_forecast_item_atual")
            .mapValue(BigDecimal.class).one().block(TEMPO);
    }

    private Item item(UUID autor, Posicao origem, Posicao destino, String quantidade) {
        return new Item(jwt.assinarPosicaoRealocacao(autor.toString(),
            json.writeValueAsString(new Linha(origem, destino, BigDecimal.ZERO, Disponibilidade.COM_ESTOQUE))),
            new BigDecimal(quantidade));
    }

    private static Posicao posicao(String ibge, String estoque, String demanda) {
        var saldo = new BigDecimal(estoque);
        var previsao = new BigDecimal(demanda);
        return new Posicao(new Chave(ibge, "08049999000175", "TESTE", "12345678901", "UN"),
            "Empresa", "Cidade", List.of("Produto"), saldo, previsao, saldo.subtract(previsao));
    }
}
