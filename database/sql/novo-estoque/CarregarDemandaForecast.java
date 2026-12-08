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
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

class CarregarDemandaForecast {
    public static void main(String[] args) throws Exception {
        boolean restaurar = args.length == 2 && args[0].equals("restaurar");
        if (args.length != 0 && !restaurar) {
            throw new IllegalArgumentException("Use sem argumentos ou restaurar <id>.");
        }
        var id = restaurar ? UUID.fromString(args[1]) : UUID.randomUUID();
        var referencia = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        try (var tentativa = TentativaCarga.iniciar(conectar("PRODUTOS_DESTINO"), "DEMANDA_UFX", "UFX", null);
             var destino = conectar("PRODUTOS_DESTINO")) {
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
                    try (var origem = conectar("PRODUTOS_ORIGEM")) {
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
        var caminho = Path.of("database/sql/novo-estoque/ufx_demanda_por_produto_parte_" + parte + ".sql");
        var sql = Files.readString(caminho).strip().replaceFirst(";$", "");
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

    private static Connection conectar(String prefixo) throws SQLException {
        return DriverManager.getConnection(variavel(prefixo + "_URL"),
            variavel(prefixo + "_USUARIO"), variavel(prefixo + "_SENHA"));
    }

    private static String variavel(String nome) {
        var valor = System.getenv(nome);
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Variável obrigatória: " + nome);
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
