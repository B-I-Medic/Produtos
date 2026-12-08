package com.medic.etl.service.forecast;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

class CarregarDemandaForecast {
    static void executarCarga(DataSource bancoDestino, DataSource bancoOrigem, String... args) throws Exception {
        boolean restaurar = args.length == 2 && args[0].equals("restaurar");
        if (args.length != 0 && !restaurar) {
            throw new IllegalArgumentException("Use sem argumentos ou restaurar <id>.");
        }
        var id = restaurar ? UUID.fromString(args[1]) : UUID.randomUUID();
        var referencia = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        try (var tentativa = TentativaCarga.iniciar(bancoDestino, "DEMANDA_UFX", "UFX", null);
             var destino = bancoDestino.getConnection()) {
            destino.setAutoCommit(false);
            try {
                try (var comando = destino.createStatement()) {
                    comando.execute("SELECT pg_advisory_xact_lock(hashtext('novo_forecast:demanda'))");
                }
                if (!restaurar) {
                    executar(destino, """
                        INSERT INTO novo_forecast_demanda_carga (id, data_referencia, possui_aprovados_diarios)
                        VALUES (?, ?, true)
                        """,
                        id, referencia);
                    executar(destino, """
                        CREATE TEMP TABLE demanda_extraida (LIKE novo_forecast_demanda, data_aprovada date)
                        ON COMMIT DROP
                        """);
                    try (var origem = bancoOrigem.getConnection()) {
                        for (int parte = 1; parte <= 2; parte++) {
                            System.out.printf("Parte %d: %d linhas.%n", parte, carregar(origem, destino, id, referencia, parte));
                        }
                    }
                    executar(destino, """
                        INSERT INTO novo_forecast_demanda
                        SELECT carga_id, fonte, codigo_empresa, codigo_produto, cod_ibge,
                               sum(consumo_bloco_1), sum(consumo_bloco_2), sum(consumo_bloco_3),
                               sum(quantidade_orcamentos_aprovados)
                        FROM demanda_extraida
                        GROUP BY carga_id, fonte, codigo_empresa, codigo_produto, cod_ibge
                        """);
                    executar(destino, """
                        INSERT INTO novo_forecast_aprovado_dia
                        SELECT carga_id, codigo_empresa, codigo_produto, cod_ibge, data_aprovada,
                               sum(quantidade_orcamentos_aprovados)
                        FROM demanda_extraida
                        WHERE data_aprovada IS NOT NULL
                        GROUP BY carga_id, codigo_empresa, codigo_produto, cod_ibge, data_aprovada
                        HAVING sum(quantidade_orcamentos_aprovados) <> 0
                        """);
                    executar(destino, "UPDATE novo_forecast_demanda_carga SET concluida_em = clock_timestamp() WHERE id = ?", id);
                }
                executar(destino, "UPDATE novo_forecast_demanda_carga SET publicada = false WHERE publicada");
                if (executar(destino, "UPDATE novo_forecast_demanda_carga SET publicada = true WHERE id = ?", id) != 1) {
                    throw new SQLException("Carga de demanda inexistente.");
                }
                tentativa.publicar(destino, "novo_forecast_demanda_carga", id);
                destino.commit();
                tentativa.confirmar();
                System.out.println("Carga de demanda publicada: " + id);
            } catch (Exception falha) {
                destino.rollback();
                tentativa.falhar(falha);
                throw falha;
            }
        }
    }

    private static long carregar(Connection origem, Connection destino, UUID id, LocalDate referencia, int parte)
            throws Exception {
        var caminho = "ufx_demanda_por_produto_parte_" + parte + ".sql";
        var sql = SqlForecast.ler(caminho).strip().replaceFirst(";$", "");
        var datas = Map.of("INICIO_HISTORICO", referencia.minusDays(90), "INICIO_BLOCO_2", referencia.minusDays(60),
            "INICIO_BLOCO_3", referencia.minusDays(30), "DATA_REFERENCIA", referencia,
            "FIM_HORIZONTE_EXCLUSIVO", referencia.plusDays(30));
        for (var entrada : datas.entrySet()) {
            sql = sql.replace("{{" + entrada.getKey() + "}}", entrada.getValue().format(DateTimeFormatter.BASIC_ISO_DATE));
        }
        if (sql.contains("{{")) {
            throw new SQLException("Parâmetro de data não reconhecido: " + caminho);
        }
        long total = 0;
        try (var consulta = origem.createStatement(); var linhas = consulta.executeQuery(sql);
             var gravacao = destino.prepareStatement("""
                 INSERT INTO demanda_extraida (carga_id, fonte, codigo_empresa, codigo_produto, cod_ibge,
                     consumo_bloco_1, consumo_bloco_2, consumo_bloco_3, quantidade_orcamentos_aprovados, data_aprovada)
                 VALUES (?, 'UFX', ?, ?, ?, coalesce(?, 0), coalesce(?, 0), coalesce(?, 0), coalesce(?, 0), ?)
                 """)) {
            while (linhas.next()) {
                gravacao.setObject(1, id);
                gravacao.setString(2, linhas.getString("codigo_empresa").strip());
                gravacao.setString(3, linhas.getString("codigo_produto").strip());
                var ibge = linhas.getInt("codigo_ibge");
                gravacao.setString(4, linhas.wasNull() ? null : Integer.toString(ibge));
                gravacao.setBigDecimal(5, linhas.getBigDecimal("consumo_bloco_1"));
                gravacao.setBigDecimal(6, linhas.getBigDecimal("consumo_bloco_2"));
                gravacao.setBigDecimal(7, linhas.getBigDecimal("consumo_bloco_3"));
                gravacao.setBigDecimal(8, linhas.getBigDecimal("quantidade_orcamentos_aprovados"));
                var dataAprovada = linhas.getInt("data_aprovada");
                gravacao.setObject(9, linhas.wasNull() ? null
                    : LocalDate.parse(Integer.toString(dataAprovada), DateTimeFormatter.BASIC_ISO_DATE));
                gravacao.addBatch();
                if (++total % 1000 == 0) {
                    gravacao.executeBatch();
                }
            }
            gravacao.executeBatch();
        }
        return total;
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
