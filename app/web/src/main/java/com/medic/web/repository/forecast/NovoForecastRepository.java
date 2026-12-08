package com.medic.web.repository.forecast;

import com.medic.web.dto.forecast.NovoForecastDTO;
import com.medic.web.dto.forecast.NovoForecastDTO.*;
import com.medic.web.dto.pagina.PaginaResponseDTO;
import com.medic.web.exception.type.NotFoundException;
import io.r2dbc.spi.Row;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Repository
public class NovoForecastRepository {
    private static final String ORIGEM = " FROM novo_forecast_item_atual WHERE ";
    private static final String TOTAIS = """
        sum(estoque_total) AS estoque_total, sum(demanda) AS demanda, sum(necessidade) AS necessidade
        """;
    private static final String GRUPO = """
        cod_ibge = :ibge
        AND anvisa IS NOT DISTINCT FROM CAST(:anvisaGrupo AS text)
        AND unidade_estoque IS NOT DISTINCT FROM CAST(:unidadeGrupo AS text)
        """;

    private final DatabaseClient banco;

    public NovoForecastRepository(DatabaseClient banco) {
        this.banco = banco;
    }

    public Mono<PaginaResponseDTO<Grupo>> listarGrupos(Filtros filtros, int pagina, int tamanho,
                                                       Ordenacao ordenacao, Direcao direcao) {
        var consulta = new Consulta(filtros);
        if ((ordenacao == null) != (direcao == null)) {
            throw new IllegalArgumentException("Informe a coluna e a direção da ordenação");
        }
        var ordem = ordenacao == null ? "" : " ORDER BY " + ordenacao.coluna() + " " + direcao.name()
            + " NULLS LAST, cod_ibge, anvisa NULLS LAST, unidade_estoque NULLS LAST";
        var sql = """
            WITH grupos AS (
                SELECT cod_ibge, municipio, anvisa, unidade_estoque, %s
                %s
                GROUP BY cod_ibge, municipio, anvisa, unidade_estoque
            )
            SELECT pagina.*, totais.total FROM (SELECT count(*) AS total FROM grupos) totais
            LEFT JOIN LATERAL (
                SELECT * FROM grupos %s LIMIT :limite OFFSET :deslocamento
            ) pagina ON true
            %s
            """.formatted(TOTAIS, consulta.from(), ordem, ordem);
        return consulta.bind(banco.sql(sql))
            .bind("limite", tamanho).bind("deslocamento", (long) (pagina - 1) * tamanho)
            .map((row, metadata) -> new LinhaPagina(row.get("total", Long.class),
                row.get("cod_ibge") == null ? null : grupo(row)))
            .all().collectList().map(linhas -> {
                int total = Math.toIntExact(linhas.getFirst().total());
                var grupos = linhas.stream().map(LinhaPagina::grupo).filter(Objects::nonNull).toList();
                return new PaginaResponseDTO<>(grupos, total, (int) ((total + (long) tamanho - 1) / tamanho));
            });
    }

    public Flux<Empresa> listarEmpresas(Filtros filtros, String ibge, String anvisa, String unidade) {
        var consulta = new Consulta(filtros).grupo(ibge, anvisa, unidade);
        var sql = "SELECT cnpj_titular, empresa, " + TOTAIS + consulta.from()
            + " GROUP BY cnpj_titular, empresa ORDER BY empresa, cnpj_titular";
        return consulta.bind(banco.sql(sql)).map((row, metadata) -> new Empresa(
            row.get("cnpj_titular", String.class), row.get("empresa", String.class),
            decimal(row, "estoque_total"), decimal(row, "demanda"), decimal(row, "necessidade"))).all();
    }

    public Flux<Produto> listarProdutos(Filtros filtros, String ibge, String anvisa, String unidade, String cnpj) {
        var consulta = new Consulta(filtros).grupo(ibge, anvisa, unidade);
        consulta.adicionar("cnpj_titular = :cnpj", "cnpj", cnpj);
        var sql = """
            SELECT codigo_produto, descricoes_produto, estoque_total, demanda, necessidade
            """ + consulta.from() + " ORDER BY codigo_produto";
        return consulta.bind(banco.sql(sql)).map((row, metadata) -> {
            var descricoes = row.get("descricoes_produto", String[].class);
            return new Produto(row.get("codigo_produto", String.class),
                descricoes == null ? List.of() : List.of(descricoes),
                decimal(row, "estoque_total"), decimal(row, "demanda"), decimal(row, "necessidade"));
        }).all();
    }

    public Flux<Carga> cargas() {
        return banco.sql("""
            SELECT v.fonte, v.consulta, (c.referencia_em AT TIME ZONE 'America/Sao_Paulo')::date AS data_referencia,
                   c.referencia_em, c.concluida_em
            FROM (VALUES ('UFX', 'INTERNO'), ('UFX', 'SEGREGADO'), ('UFX', 'VP'),
                         ('S00', 'INTERNO'), ('S00', 'SEGREGADO'), ('S00', 'ARMAZENADO'), ('IND', 'INTERNO')) v(fonte, consulta)
            LEFT JOIN novo_estoque_carga c ON c.fonte = v.fonte AND c.categoria = v.consulta AND c.publicada
            UNION ALL
            SELECT 'UFX', 'DEMANDA', c.data_referencia, NULL::timestamptz, c.concluida_em
            FROM (VALUES (1)) base(id)
            LEFT JOIN novo_forecast_demanda_carga c ON c.publicada
            ORDER BY fonte, consulta
            """).map((row, metadata) -> new Carga(row.get("fonte", String.class),
                row.get("consulta", String.class), row.get("data_referencia", LocalDate.class),
                row.get("referencia_em", OffsetDateTime.class), row.get("concluida_em", OffsetDateTime.class))).all();
    }

    public Mono<Indicadores> indicadores(String ibge, String anvisa, String unidade, String cnpj, String produto) {
        var consulta = new Consulta(new Filtros(null, null, null)).grupo(ibge, anvisa, unidade);
        consulta.adicionar("cnpj_titular = :cnpj", "cnpj", cnpj);
        consulta.adicionar("codigo_produto = :produto", "produto", produto);
        var sql = """
            WITH item AS (SELECT * %s)
            SELECT c.data_referencia, c.possui_aprovados_diarios,
                   coalesce(d.bloco1, 0) AS bloco1, coalesce(d.bloco2, 0) AS bloco2,
                   coalesce(d.bloco3, 0) AS bloco3, coalesce(d.aprovados, 0) AS aprovados,
                   coalesce(agenda.total, 0) AS aprovados_7_dias, agenda.datas, agenda.quantidades
            FROM item i
            LEFT JOIN novo_forecast_demanda_carga c ON c.publicada
            LEFT JOIN LATERAL (
                SELECT sum(d.consumo_bloco_1) AS bloco1, sum(d.consumo_bloco_2) AS bloco2,
                       sum(d.consumo_bloco_3) AS bloco3, sum(d.quantidade_orcamentos_aprovados) AS aprovados,
                       array_agg(d.codigo_empresa) AS empresas
                FROM novo_forecast_demanda d
                JOIN novo_estoque_empresa_origem e ON e.fonte = d.fonte AND e.codigo_empresa = d.codigo_empresa
                LEFT JOIN novo_estoque_produto p ON p.fonte = d.fonte
                    AND p.codigo_empresa = d.codigo_empresa AND p.codigo_produto = d.codigo_produto
                WHERE d.carga_id = c.id AND e.cnpj_titular = i.cnpj_titular
                    AND btrim(p.codigo_tipo) ~ '^1([.]0+)?$'
                    AND d.cod_ibge = i.cod_ibge AND d.codigo_produto = i.codigo_produto
                    AND NULLIF(btrim(p.anvisa), '') IS NOT DISTINCT FROM i.anvisa
                    AND NULLIF(btrim(p.unidade_estoque), '') IS NOT DISTINCT FROM i.unidade_estoque
            ) d ON true
            LEFT JOIN LATERAL (
                SELECT sum(qtd) AS total, array_agg(data::text ORDER BY data) AS datas,
                       array_agg(qtd ORDER BY data) AS quantidades
                FROM (
                    SELECT a.data_prevista AS data, sum(a.quantidade) AS qtd
                    FROM novo_forecast_aprovado_dia a
                    WHERE a.carga_id = c.id AND a.codigo_empresa = ANY(d.empresas)
                        AND a.cod_ibge = i.cod_ibge AND a.codigo_produto = i.codigo_produto
                        AND a.data_prevista >= c.data_referencia AND a.data_prevista < c.data_referencia + 7
                    GROUP BY a.data_prevista
                ) por_dia
            ) agenda ON c.possui_aprovados_diarios
            """.formatted(consulta.from());
        return consulta.bind(banco.sql(sql)).map((row, meta) -> mapearIndicadores(row)).one()
            .switchIfEmpty(Mono.error(new NotFoundException("produto do forecast", produto, "código")));
    }

    private static Indicadores mapearIndicadores(Row row) {
        var data = row.get("data_referencia", LocalDate.class);
        if (data == null) {
            return new Indicadores(null, List.of(), null, null, null, null);
        }
        var bloco1 = decimal(row, "bloco1");
        var bloco3 = decimal(row, "bloco3");
        var diario = Boolean.TRUE.equals(row.get("possui_aprovados_diarios", Boolean.class));
        var agenda = new ArrayList<AprovadoDia>();
        var datas = row.get("datas", String[].class);
        if (datas != null) {
            var quantidades = row.get("quantidades", BigDecimal[].class);
            for (int i = 0; i < datas.length; i++) {
                agenda.add(new AprovadoDia(LocalDate.parse(datas[i]), quantidades[i]));
            }
        }
        return new Indicadores(data, List.of(
            new BlocoConsumo(data.minusDays(90), data.minusDays(61), bloco1),
            new BlocoConsumo(data.minusDays(60), data.minusDays(31), decimal(row, "bloco2")),
            new BlocoConsumo(data.minusDays(30), data.minusDays(1), bloco3)),
            bloco3.subtract(bloco1).divide(BigDecimal.valueOf(2)), decimal(row, "aprovados"),
            diario ? decimal(row, "aprovados_7_dias") : null, diario ? agenda : null);
    }

    private static Grupo grupo(Row row) {
        var anvisa = row.get("anvisa", String.class);
        var unidade = row.get("unidade_estoque", String.class);
        return new Grupo(row.get("cod_ibge", String.class), row.get("municipio", String.class), anvisa, unidade,
            anvisa == null ? NovoForecastDTO.SEM_ANVISA : anvisa,
            unidade == null ? NovoForecastDTO.SEM_UNIDADE : unidade,
            decimal(row, "estoque_total"), decimal(row, "demanda"), decimal(row, "necessidade"));
    }

    private static BigDecimal decimal(Row row, String coluna) {
        return row.get(coluna, BigDecimal.class);
    }

    private record LinhaPagina(long total, Grupo grupo) {}

    private static final class Consulta {
        private final List<String> condicoes = new ArrayList<>();
        private final Map<String, Object> parametros = new HashMap<>();

        private Consulta(Filtros filtros) {
            condicoes.add("true");
            lista("cod_ibge", "municipios", filtros.municipio());
            lista("codigo_produto", "produtos", filtros.codigoProduto());
            filtrarAnvisa(filtros.anvisa());
        }

        private void filtrarAnvisa(List<String> valores) {
            if (valores == null || valores.isEmpty()) {
                return;
            }
            boolean semAnvisa = valores.contains(NovoForecastDTO.SEM_ANVISA);
            if (valores.contains(NovoForecastDTO.COM_ANVISA)) {
                if (!semAnvisa) {
                    condicoes.add("anvisa IS NOT NULL");
                }
                return;
            }
            var registros = valores.stream().filter(a -> !a.equals(NovoForecastDTO.SEM_ANVISA)).toList();
            if (semAnvisa && registros.isEmpty()) {
                condicoes.add("anvisa IS NULL");
            } else if (semAnvisa) {
                adicionar("(anvisa IS NULL OR anvisa IN (:anvisas))", "anvisas", registros);
            } else {
                lista("anvisa", "anvisas", registros);
            }
        }

        private void lista(String coluna, String nome, List<String> valores) {
            if (valores != null && !valores.isEmpty()) {
                adicionar(coluna + " IN (:" + nome + ")", nome, valores);
            }
        }

        private void adicionar(String condicao, String nome, Object valor) {
            condicoes.add(condicao);
            parametros.put(nome, valor);
        }

        private Consulta grupo(String ibge, String anvisa, String unidade) {
            adicionar(GRUPO, "ibge", ibge);
            parametros.put("anvisaGrupo", anvisa.equals(NovoForecastDTO.SEM_ANVISA) ? null : anvisa);
            parametros.put("unidadeGrupo", unidade.equals(NovoForecastDTO.SEM_UNIDADE) ? null : unidade);
            return this;
        }

        private String from() {
            return ORIGEM + String.join(" AND ", condicoes);
        }

        private DatabaseClient.GenericExecuteSpec bind(DatabaseClient.GenericExecuteSpec sql) {
            for (var entrada : parametros.entrySet()) {
                sql = entrada.getValue() == null ? sql.bindNull(entrada.getKey(), String.class)
                    : sql.bind(entrada.getKey(), entrada.getValue());
            }
            return sql;
        }
    }
}
