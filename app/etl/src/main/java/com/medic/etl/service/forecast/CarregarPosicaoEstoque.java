package com.medic.etl.service.forecast;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

class CarregarPosicaoEstoque {
    private record Extracao(String fonte, String categoria, List<String> arquivos) {}

    private static final Extracao UFX_INTERNO =
        new Extracao("UFX", "INTERNO", List.of("ufx_estoque_interno_carga.sql"));
    private static final Extracao UFX_SEGREGADO =
        new Extracao("UFX", "SEGREGADO", List.of("ufx_estoque_segregado_carga.sql"));
    private static final Extracao UFX_VP =
        new Extracao("UFX", "VP", List.of("ufx_estoque_vp_carga_1.sql", "ufx_estoque_vp_carga_2.sql"));
    private static final Extracao S00_SEGREGADO =
        new Extracao("S00", "SEGREGADO", List.of(
            "s00_estoque_segregado_carga_1.sql", "s00_estoque_segregado_carga_2.sql",
            "s00_estoque_segregado_carga_3.sql", "s00_estoque_segregado_carga_4.sql"));
    private static final Extracao S00_INTERNO =
        new Extracao("S00", "INTERNO", List.of("s00_estoque_proprio_carga.sql"));
    private static final Extracao IND_INTERNO =
        new Extracao("IND", "INTERNO", List.of("ind_estoque_interno_carga.sql"));
    private static final Extracao S00_ARMAZENADO = new Extracao("S00", "ARMAZENADO", List.of(
        "s00_estoque_armazenado_carga_01.sql", "s00_estoque_armazenado_carga_21.sql",
        "s00_estoque_armazenado_carga_41.sql", "s00_estoque_armazenado_carga_61.sql"));

    private static final String POSICOES = """
        CREATE TEMP TABLE saldos ON COMMIT DROP AS
        SELECT empresa, produto, lote_interno, lote_fabricante, validade,
               local_segregado, cod_ibge, numero_vale,
               sum(quantidade) AS quantidade
        FROM saldos_extraidos
        GROUP BY empresa, produto, lote_interno, lote_fabricante, validade, local_segregado, cod_ibge, numero_vale
        HAVING sum(quantidade) <> 0
        """;

    private static final String LOTES = """
        INSERT INTO novo_estoque_lote (
            carga_id, fonte, codigo_empresa, codigo_produto, codigo_interno, codigo_fabricante, validade
        )
        SELECT ?, ?, l.empresa, l.produto, l.lote_interno, l.lote_fabricante, l.validade
        FROM (
            SELECT DISTINCT empresa, produto, lote_interno, lote_fabricante, validade
            FROM saldos
            WHERE lote_interno IS NOT NULL OR lote_fabricante IS NOT NULL OR validade IS NOT NULL
        ) l
        """;

    private static final String PUBLICAR_POSICOES = """
        INSERT INTO novo_estoque_posicao (
            carga_id, fonte, codigo_empresa, codigo_produto, cod_ibge, lote_id,
            codigo_local_segregado, numero_vale, quantidade
        )
        SELECT c.id, c.fonte, s.empresa, s.produto, coalesce(s.cod_ibge, local.cod_ibge), l.id,
               s.local_segregado, s.numero_vale, s.quantidade
        FROM saldos s
        JOIN novo_estoque_carga c ON c.id = ?
        LEFT JOIN novo_estoque_empresa_origem e ON e.fonte = c.fonte AND e.codigo_empresa = s.empresa
        LEFT JOIN novo_estoque_empresa local ON local.cnpj =
            CASE WHEN c.categoria = 'ARMAZENADO' THEN e.cnpj_unidade
                 WHEN c.categoria = 'INTERNO' THEN e.cnpj_titular END
        LEFT JOIN novo_estoque_lote l ON l.carga_id = c.id
            AND l.codigo_empresa = s.empresa AND l.codigo_produto = s.produto
            AND l.codigo_interno IS NOT DISTINCT FROM s.lote_interno
            AND l.codigo_fabricante IS NOT DISTINCT FROM s.lote_fabricante
            AND l.validade IS NOT DISTINCT FROM s.validade
        """;

    static void executarCarga(DataSource bancoDestino, DataSource bancoOrigem, String... args) throws Exception {
        var restaurar = args.length == 3 && args[1].equals("restaurar");
        if (args.length != 1 && !restaurar) {
            throw new IllegalArgumentException(
                "Use UFX_INTERNO, UFX_SEGREGADO, UFX_VP, S00_INTERNO, S00_SEGREGADO, S00_ARMAZENADO ou IND_INTERNO"
                    + ", com restaurar <id> opcional.");
        }
        var extracao = switch (args[0]) {
            case "UFX_INTERNO" -> UFX_INTERNO;
            case "UFX_SEGREGADO" -> UFX_SEGREGADO;
            case "UFX_VP" -> UFX_VP;
            case "S00_SEGREGADO" -> S00_SEGREGADO;
            case "S00_INTERNO" -> S00_INTERNO;
            case "S00_ARMAZENADO" -> S00_ARMAZENADO;
            case "IND_INTERNO" -> IND_INTERNO;
            default -> throw new IllegalArgumentException("Extração desconhecida: " + args[0]);
        };
        var carga = restaurar ? UUID.fromString(args[2]) : UUID.randomUUID();
        try (var tentativa = TentativaCarga.iniciar(bancoDestino, "ESTOQUE_" + args[0], extracao.fonte(), extracao.categoria());
             var destino = bancoDestino.getConnection()) {
            destino.setAutoCommit(false);
            try {
                try (var comando = destino.prepareStatement("SELECT pg_advisory_xact_lock(hashtext(?))")) {
                    comando.setString(1, "novo_estoque:" + extracao.fonte() + ":" + extracao.categoria());
                    comando.execute();
                }
                if (!restaurar) {
                    carregar(destino, bancoOrigem, carga, extracao);
                    executar(destino, "UPDATE novo_estoque_carga SET concluida_em = clock_timestamp() WHERE id = ?", carga);
                }
                executar(destino, """
                    UPDATE novo_estoque_carga SET publicada = false
                    WHERE fonte = ? AND categoria = ? AND publicada
                    """, extracao.fonte(), extracao.categoria());
                if (executar(destino, """
                    UPDATE novo_estoque_carga SET publicada = true
                    WHERE id = ? AND fonte = ? AND categoria = ?
                    """, carga, extracao.fonte(), extracao.categoria()) != 1) {
                    throw new SQLException("Carga inexistente para a fonte e categoria: " + carga);
                }
                tentativa.publicar(destino, "novo_estoque_carga", carga);
                destino.commit();
                tentativa.confirmar();
                System.out.printf("Carga %s %s publicada: %s%n", extracao.fonte(), extracao.categoria(), carga);
            } catch (Exception falha) {
                destino.rollback();
                tentativa.falhar(falha);
                throw falha;
            }
        }
    }

    private static void carregar(Connection destino, DataSource bancoOrigem, UUID carga, Extracao extracao) throws Exception {
        executar(destino, """
            CREATE TEMP TABLE saldos_extraidos (
                empresa text NOT NULL, produto text NOT NULL CHECK (btrim(produto) <> ''),
                lote_interno text, lote_fabricante text, validade date, local_segregado text,
                cod_ibge text, numero_vale text, quantidade numeric NOT NULL
            ) ON COMMIT DROP
            """);
        long total = 0;
        try (var origem = bancoOrigem.getConnection()) {
            for (var arquivo : extracao.arquivos()) {
                var extraidas = extrair(origem, destino, arquivo, extracao.categoria());
                System.out.printf("%s: %d linhas extraidas.%n", arquivo, extraidas);
                total += extraidas;
            }
        }
        if (total == 0) {
            throw new SQLException("Extracao vazia. A carga anterior foi preservada.");
        }
        executar(destino, POSICOES);
        executar(destino, """
            INSERT INTO novo_estoque_carga (id, fonte, categoria, referencia_em)
            VALUES (?, ?, ?, now())
            """, carga, extracao.fonte(), extracao.categoria());
        var lotes = executar(destino, LOTES, carga, extracao.fonte());
        var posicoes = executar(destino, PUBLICAR_POSICOES, carga);
        System.out.printf("%d linhas extraidas, %d lotes, %d posicoes.%n", total, lotes, posicoes);
    }

    private static long extrair(Connection origem, Connection destino, String arquivo, String categoria) throws Exception {
        var sql = SqlForecast.ler(arquivo);
        long total = 0;
        try (var consulta = origem.createStatement();
             var linhas = consulta.executeQuery(sql.strip().replaceFirst(";$", ""));
             var gravacao = destino.prepareStatement("INSERT INTO saldos_extraidos VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            while (linhas.next()) {
                gravacao.setString(1, linhas.getString("codigo_empresa").strip());
                gravacao.setString(2, linhas.getString("codigo_produto").strip());
                gravacao.setString(3, limpar(linhas.getString("codigo_lote_interno")));
                gravacao.setString(4, limpar(linhas.getString("codigo_lote_fabricante")));
                gravacao.setObject(5, validade(linhas.getInt("ano_validade"),
                    linhas.getInt("mes_validade"), linhas.getInt("dia_validade")));
                String local = null;
                if (categoria.equals("SEGREGADO")) {
                    var codigoLocal = linhas.getInt("codigo_local_segregado");
                    if (!linhas.wasNull()) {
                        local = Integer.toString(codigoLocal);
                    }
                }
                gravacao.setString(6, local);
                String ibge = null;
                String vale = null;
                if (categoria.equals("VP")) {
                    var codigoIbge = linhas.getInt("codigo_ibge");
                    vale = limpar(linhas.getString("numero_vale"));
                    if (codigoIbge < 1000000 || codigoIbge > 9999999) {
                        throw new SQLException("Município ausente ou inválido no vale " + vale
                            + " da empresa " + linhas.getString("codigo_empresa"));
                    }
                    ibge = Integer.toString(codigoIbge);
                }
                gravacao.setString(7, ibge);
                gravacao.setString(8, vale);
                gravacao.setBigDecimal(9, linhas.getBigDecimal("quantidade"));
                gravacao.addBatch();
                if (++total % 1000 == 0) {
                    gravacao.executeBatch();
                }
            }
            gravacao.executeBatch();
        }
        return total;
    }

    private static LocalDate validade(int ano, int mes, int dia) {
        if (ano < 1000 || ano > 9999) {
            return null;
        }
        try {
            return LocalDate.of(ano, mes, dia);
        } catch (DateTimeException invalida) {
            return null;
        }
    }

    private static String limpar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.strip();
    }

    private static int executar(Connection destino, String sql, Object... parametros) throws SQLException {
        try (var comando = destino.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                comando.setObject(i + 1, parametros[i]);
            }
            return comando.executeUpdate();
        }
    }

}
