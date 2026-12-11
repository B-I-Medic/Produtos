package com.medic.etl.service.forecast;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** A conexão de controle persiste a tentativa mesmo quando a importação sofre rollback. */
public final class TentativaCarga implements AutoCloseable {
    private final Connection controle;
    private final UUID id = UUID.randomUUID();
    private final ScheduledExecutorService atividade;
    private boolean concluida;
    private String erro = "Execução encerrada antes da publicação";

    private TentativaCarga(DataSource banco, String rotina, String fonte, String categoria) throws SQLException {
        controle = banco.getConnection();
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
            var contexto = DisparoCarga.atual();
            executar(controle, """
                INSERT INTO processamento(id,iniciado_em,status,entidade,tipo_disparo,rotina,fonte,categoria,
                    solicitado_por,executor_id,atividade_em,solicitacao_id,processamento_pai_id)
                VALUES (?,clock_timestamp(),'INICIADO','CARGA',?,?,?,?,?,?,clock_timestamp(),?,?)
                """, id, contexto == null ? "MANUAL" : contexto.tipo(), rotina, fonte, categoria,
                contexto == null ? null : contexto.usuario(), UUID.randomUUID(), contexto == null || contexto.processamentoPai() != null ? null : contexto.solicitacao(),
                contexto == null ? null : contexto.processamentoPai());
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

    public UUID id() { return id; }

    public static TentativaCarga iniciar(DataSource banco, String rotina, String fonte, String categoria) throws SQLException {
        return new TentativaCarga(banco, rotina, fonte, categoria);
    }

    public void publicar(Connection destino, String tabela, UUID carga) throws SQLException {
        if (tabela != null) {
            if (!java.util.Set.of("carga_estoque","carga_custo_medio",
                    "carga_demanda").contains(tabela)) {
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
