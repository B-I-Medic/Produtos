import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

class CarregarCustoMedio {
    public static void main(String[] args) throws Exception {
        var restaurar = args.length == 3 && args[1].equals("restaurar");
        if ((args.length != 1 && !restaurar) || !Set.of("UFX", "S00", "IND").contains(args[0])) {
            throw new IllegalArgumentException("Use UFX, S00 ou IND, com restaurar <id> opcional.");
        }
        var fonte = args[0];
        var carga = restaurar ? UUID.fromString(args[2]) : UUID.randomUUID();
        try (var tentativa = TentativaCarga.iniciar(conectar("PRODUTOS_DESTINO"), "CUSTOS_" + fonte, fonte, null);
             var destino = conectar("PRODUTOS_DESTINO")) {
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
                    System.out.printf("%s: %d custos extraídos.%n", fonte, carregar(destino, fonte, carga));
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

    private static long carregar(Connection destino, String fonte, UUID carga) throws Exception {
        var caminho = Path.of("database/sql/novo-estoque", fonte.toLowerCase(Locale.ROOT) + "_custo_medio_carga.sql");
        var sql = Files.readString(caminho).strip().replaceFirst(";$", "");
        long total = 0;
        try (var origem = conectar("PRODUTOS_ORIGEM"); var consulta = origem.createStatement();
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

    private static Connection conectar(String prefixo) throws SQLException {
        return DriverManager.getConnection(variavel(prefixo + "_URL"),
            variavel(prefixo + "_USUARIO"), variavel(prefixo + "_SENHA"));
    }

    private static String variavel(String nome) {
        var valor = System.getenv(nome);
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Variavel obrigatoria: " + nome);
        }
        return valor;
    }
}

/** A conexão de controle persiste a tentativa mesmo quando a importação sofre rollback. */
final class TentativaCarga implements AutoCloseable {
    private final Connection controle;
    private final UUID id = UUID.randomUUID();
    private final ScheduledExecutorService atividade;
    private boolean concluida;
    private String erro = "Execução encerrada antes da publicação";

    private TentativaCarga(Connection conexao, String rotina, String fonte, String categoria) throws SQLException {
        controle = conexao;
        try {
            controle.setAutoCommit(true);
            try (var stmt = controle.prepareStatement("SELECT pg_try_advisory_lock(hashtext(?))")) {
                stmt.setString(1, "tentativa:" + rotina);
                try (var rs = stmt.executeQuery()) {
                    rs.next();
                    if (!rs.getBoolean(1)) throw new SQLException("Rotina já está em execução: " + rotina);
                }
            }
            // Só recupera tentativas da mesma rotina após adquirir sua trava.
            executar(controle, """
                UPDATE processamento SET status='INTERROMPIDO', concluido_em=clock_timestamp(),
                    mensagem_erro='Executor anterior perdeu a conexão'
                WHERE rotina=? AND status='INICIADO'
                """, rotina);

            executar(controle, """
                INSERT INTO processamento(id,iniciado_em,status,entidade,tipo_disparo,rotina,fonte,categoria,
                    solicitado_por,executor_id,atividade_em,solicitacao_id)
                VALUES (?,clock_timestamp(),'INICIADO','CARGA',?,?,?,?,?,?,clock_timestamp(),?)
                """, id, "MANUAL", rotina, fonte, categoria,
                null, UUID.randomUUID(), null);
        } catch (SQLException e) {
            try (var stmt=controle.createStatement()) { stmt.execute("SELECT pg_advisory_unlock_all()"); }
            finally { controle.close(); }
            throw e;
        }
        atividade = Executors.newSingleThreadScheduledExecutor(r -> {
            var thread = new Thread(r, "atividade-carga");
            thread.setDaemon(true);
            return thread;
        });
        atividade.scheduleWithFixedDelay(() -> {
            synchronized (this) {
                if (concluida) return;
                try {
                    executar(controle, "UPDATE processamento SET atividade_em=clock_timestamp() WHERE id=?", id);
                } catch (SQLException e) {
                    System.err.println("Falha ao atualizar atividade da tentativa " + id);
                }
            }
        }, 30, 30, TimeUnit.SECONDS);
    }

    public static TentativaCarga iniciar(Connection conexao, String rotina, String fonte, String categoria) throws SQLException {
        return new TentativaCarga(conexao, rotina, fonte, categoria);
    }

    public void publicar(Connection destino, String tabela, UUID carga) throws SQLException {
        if (tabela != null) {
            if (!java.util.Set.of("novo_estoque_carga","novo_estoque_custo_carga",
                    "novo_forecast_demanda_carga").contains(tabela)) {
                throw new IllegalArgumentException("Tabela de carga inválida");
            }
            executar(destino, "UPDATE " + tabela + " SET processamento_id=? WHERE id=?", id, carga);
        }
        executar(destino, """
            UPDATE processamento SET status='CONCLUIDO',concluido_em=clock_timestamp(),
                atividade_em=clock_timestamp() WHERE id=?
            """, id);
    }

    public synchronized void confirmar() { concluida = true; }

    public void falhar(Exception e) {
        // Mensagens do driver podem conter URLs, SQL e credenciais.
        erro = e.getClass().getSimpleName();
        if (e instanceof SQLException sql && sql.getSQLState() != null) erro += " (SQLSTATE " + sql.getSQLState() + ")";
    }

    @Override
    public synchronized void close() throws SQLException {
        atividade.shutdownNow();
        try {
            if (!concluida) executar(controle, """
                UPDATE processamento SET status='FALHOU',concluido_em=clock_timestamp(),mensagem_erro=?
                WHERE id=? AND status='INICIADO'
                """, erro, id);
        } finally {
            // Conexões do pool precisam liberar explicitamente travas de sessão.
            try (var stmt=controle.createStatement()) { stmt.execute("SELECT pg_advisory_unlock_all()"); }
            finally { controle.close(); }
        }
    }

    private static void executar(Connection c, String sql, Object... valores) throws SQLException {
        try (var stmt=c.prepareStatement(sql)) {
            for (int i=0;i<valores.length;i++) stmt.setObject(i+1,valores[i]);
            stmt.executeUpdate();
        }
    }
}
