package com.medic.etl.service.forecast;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

class CarregarCustoMedio {
    static void executarCarga(DataSource bancoDestino, DataSource bancoOrigem, String... args) throws Exception {
        var restaurar = args.length == 3 && args[1].equals("restaurar");
        if ((args.length != 1 && !restaurar) || !Set.of("UFX", "S00", "IND").contains(args[0])) {
            throw new IllegalArgumentException("Use UFX, S00 ou IND, com restaurar <id> opcional.");
        }
        var fonte = args[0];
        var carga = restaurar ? UUID.fromString(args[2]) : UUID.randomUUID();
        try (var tentativa = TentativaCarga.iniciar(bancoDestino, "CUSTOS_" + fonte, fonte, null);
             var destino = bancoDestino.getConnection()) {
            destino.setAutoCommit(false);
            try {
                try (var comando = destino.prepareStatement("SELECT pg_advisory_xact_lock(hashtext(?))")) {
                    comando.setString(1, "novo_estoque:custo:" + fonte);
                    comando.execute();
                }
                if (!restaurar) {
                    executar(destino, """
                        INSERT INTO novo_estoque_custo_carga (id, fonte, referencia_em)
                        VALUES (?, ?, now())
                        """, carga, fonte);
                    System.out.printf("%s: %d custos extraídos.%n", fonte, carregar(destino, bancoOrigem, fonte, carga));
                }
                executar(destino, """
                    UPDATE novo_estoque_custo_carga SET publicada = false WHERE fonte = ? AND publicada
                    """, fonte);
                if (executar(destino, """
                    UPDATE novo_estoque_custo_carga SET publicada = true WHERE id = ? AND fonte = ?
                    """, carga, fonte) != 1) {
                    throw new SQLException("Carga de custo inexistente para a fonte: " + carga);
                }
                executar(destino, "UPDATE novo_estoque_custo_carga SET concluida_em=clock_timestamp() WHERE id=?", carga);
                tentativa.publicar(destino, "novo_estoque_custo_carga", carga);
                destino.commit();
                tentativa.confirmar();
                System.out.printf("Carga de custo %s publicada: %s%n", fonte, carga);
            } catch (Exception falha) {
                destino.rollback();
                tentativa.falhar(falha);
                throw falha;
            }
        }
    }

    private static long carregar(Connection destino, DataSource bancoOrigem, String fonte, UUID carga) throws Exception {
        var caminho = fonte.toLowerCase(Locale.ROOT) + "_custo_medio_carga.sql";
        var sql = SqlForecast.ler(caminho).strip().replaceFirst(";$", "");
        long total = 0;
        try (var origem = bancoOrigem.getConnection(); var consulta = origem.createStatement();
             var linhas = consulta.executeQuery(sql); var gravacao = destino.prepareStatement("""
                 INSERT INTO novo_estoque_custo_medio
                     (carga_id, fonte, codigo_empresa, codigo_produto, custo_unitario)
                 VALUES (?, ?, ?, ?, ?)
                 """)) {
            while (linhas.next()) {
                gravacao.setObject(1, carga);
                gravacao.setString(2, fonte);
                gravacao.setString(3, "%02d".formatted(linhas.getInt("codigo_empresa")));
                gravacao.setString(4, linhas.getString("codigo_produto").strip());
                gravacao.setBigDecimal(5, linhas.getBigDecimal("custo_unitario"));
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
