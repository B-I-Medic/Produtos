package com.medic.etl.service.forecast;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Set;

// Executar com Java 21 e os drivers JDBC do PostgreSQL e da fonte.
class CarregarCadastroProduto {
    private static final String MAPA = """
        SELECT view_produto
        FROM novo_estoque_empresa_origem
        WHERE fonte = ?
        ORDER BY codigo_empresa
        FOR UPDATE
        """;

    private static final String TEMPORARIA = """
        CREATE TEMP TABLE produtos_extraidos (
            view_produto text NOT NULL,
            codigo_produto text NOT NULL CHECK (btrim(codigo_produto) <> ''),
            descricao text,
            anvisa text,
            unidade_estoque text,
            codigo_tipo text,
            descricao_tipo text,
            topico text,
            PRIMARY KEY (view_produto, codigo_produto)
        ) ON COMMIT DROP
        """;

    private static final String PUBLICAR = """
        INSERT INTO novo_estoque_produto (
            fonte, codigo_empresa, codigo_produto, descricao, anvisa,
            unidade_estoque, codigo_tipo, descricao_tipo, topico, atualizado_em, ativo
        )
        SELECT e.fonte, e.codigo_empresa, p.codigo_produto, p.descricao, p.anvisa,
               p.unidade_estoque, p.codigo_tipo, p.descricao_tipo, p.topico, now(), true
        FROM novo_estoque_empresa_origem e
        JOIN produtos_extraidos p ON p.view_produto = e.view_produto
        WHERE e.fonte = ?
        ON CONFLICT (fonte, codigo_empresa, codigo_produto) DO UPDATE
        SET descricao = excluded.descricao, anvisa = excluded.anvisa,
            unidade_estoque = excluded.unidade_estoque, codigo_tipo = excluded.codigo_tipo,
            descricao_tipo = excluded.descricao_tipo, topico = excluded.topico,
            atualizado_em = excluded.atualizado_em, ativo = true
        """;

    private static final String INATIVAR_AUSENTES = """
        UPDATE novo_estoque_produto p
        SET ativo = false, atualizado_em = now()
        FROM novo_estoque_empresa_origem e
        WHERE p.fonte = ? AND p.ativo
          AND e.fonte = p.fonte AND e.codigo_empresa = p.codigo_empresa
          AND NOT EXISTS (
              SELECT 1 FROM produtos_extraidos x
              WHERE x.view_produto = e.view_produto AND x.codigo_produto = p.codigo_produto
          )
        """;

    static void executarCarga(DataSource bancoDestino, DataSource bancoOrigem, String... args) throws Exception {
        if (args.length != 1 || !Set.of("UFX", "S00", "IND").contains(args[0])) {
            throw new IllegalArgumentException("Informe UFX, S00 ou IND.");
        }
        var fonte = args[0];
        var arquivo = "cadastro_produtos_" + fonte.toLowerCase(Locale.ROOT) + ".sql";
        var sql = SqlForecast.ler(arquivo)
            .replaceAll("(?m)^--[^\\r\\n]*", "").strip();

        try (var tentativa = TentativaCarga.iniciar(bancoDestino, "PRODUTOS_" + fonte, fonte, null);
             var destino = bancoDestino.getConnection(); var origem = bancoOrigem.getConnection()) {
            destino.setAutoCommit(false);
            try {
                var views = bloquearMapa(destino, fonte);
                try (var comando = destino.createStatement()) {
                    comando.execute(TEMPORARIA);
                }
                var extraidos = extrair(origem, destino, fonte, sql, views);
                if (extraidos == 0) {
                    throw new SQLException("Origem vazia. A carga anterior foi preservada.");
                }
                var publicados = executar(destino, PUBLICAR, fonte);
                var inativados = executar(destino, INATIVAR_AUSENTES, fonte);
                tentativa.publicar(destino, null, null);
                destino.commit();
                tentativa.confirmar();
                System.out.printf("%s: %d extraidos, %d publicados, %d inativados.%n",
                    fonte, extraidos, publicados, inativados);
            } catch (Exception falha) {
                destino.rollback();
                tentativa.falhar(falha);
                throw falha;
            }
        }
    }


    private static Set<String> bloquearMapa(Connection destino, String fonte) throws SQLException {
        var views = new java.util.HashSet<String>();
        try (var comando = destino.prepareStatement(MAPA)) {
            comando.setString(1, fonte);
            try (var linhas = comando.executeQuery()) {
                while (linhas.next()) {
                    views.add(linhas.getString(1));
                }
            }
        }
        if (views.isEmpty()) {
            throw new SQLException("Fonte sem mapeamento: " + fonte);
        }
        return views;
    }

    private static long extrair(Connection origem, Connection destino, String fonte, String sql,
                                Set<String> views) throws SQLException {
        var industrial = fonte.equals("IND");
        long total = 0;
        try (var consulta = origem.createStatement();
             var linhas = consulta.executeQuery(sql);
             var gravacao = destino.prepareStatement("INSERT INTO produtos_extraidos VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
            while (linhas.next()) {
                var cadastro = linhas.getString("cadastro_origem");
                var view = industrial ? "dbrnv.erpr" + cadastro + "ms" : "SYSADM.VETEPR" + cadastro;
                if (!views.contains(view)) {
                    throw new SQLException("Cadastro fora do mapa: " + view);
                }
                gravacao.setString(1, view);
                gravacao.setString(2, linhas.getString("codigo_produto"));
                gravacao.setString(3, linhas.getString("descricao"));
                gravacao.setString(4, linhas.getString("anvisa"));
                gravacao.setString(5, linhas.getString("unidade_estoque"));
                gravacao.setString(6, linhas.getString("codigo_tipo"));
                gravacao.setString(7, industrial ? linhas.getString("descricao_tipo") : null);
                gravacao.setString(8, industrial ? null : linhas.getString("topico"));
                gravacao.addBatch();
                if (++total % 1000 == 0) {
                    gravacao.executeBatch();
                }
            }
            gravacao.executeBatch();
        }
        return total;
    }

    private static int executar(Connection destino, String sql, String fonte) throws SQLException {
        try (var comando = destino.prepareStatement(sql)) {
            comando.setString(1, fonte);
            return comando.executeUpdate();
        }
    }
}
