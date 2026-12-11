package com.medic.etl.config.schedule;

import com.medic.etl.service.schedule.job.Job;
import com.medic.etl.service.forecast.DisparoCarga;
import com.medic.etl.service.forecast.TentativaCarga;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.UUID;
import java.util.concurrent.Executor;

@Service
public class ExecucaoRotinaService {
    private final DataSource destino;
    private final JdbcTemplate banco;
    private final Executor executor;
    private final ObjectProvider<DynamicSchedulingConfig> configuracao;

    public ExecucaoRotinaService(@Qualifier("pgDataSource") DataSource destino,
            @Qualifier("pgJdbcTemplate") JdbcTemplate banco,
            @Qualifier("etlExecutor") Executor executor,
            ObjectProvider<DynamicSchedulingConfig> configuracao) {
        this.destino=destino;
        this.banco=banco;
        this.executor=executor;
        this.configuracao=configuracao;
    }

    @Scheduled(fixedDelay = 15000)
    public void verificarAgendamentos() throws Exception {
        for (var job:configuracao.getObject().todasRotinas()) {
            boolean devido=false;
            try (var c=destino.getConnection()) {
                c.setAutoCommit(false);
                try (var s=c.prepareStatement("""
                    SELECT cron,ativo,ultima_verificacao,clock_timestamp() AS agora
                    FROM agendamento_rotina WHERE job=? FOR UPDATE SKIP LOCKED
                    """)) {
                    s.setString(1,job.getJob().name());
                    try (var r=s.executeQuery()) {
                        if (r.next()) {
                            var agora=r.getObject("agora",java.time.OffsetDateTime.class);
                            var ultima=r.getObject("ultima_verificacao",java.time.OffsetDateTime.class);
                            var proxima=org.springframework.scheduling.support.CronExpression.parse(r.getString("cron"))
                                .next(ultima.atZoneSameInstant(java.time.ZoneId.of("America/Sao_Paulo")));
                            devido=r.getBoolean("ativo") && proxima!=null && !proxima.toInstant().isAfter(agora.toInstant());
                            try (var u=c.prepareStatement("UPDATE agendamento_rotina SET ultima_verificacao=? WHERE job=?")) {
                                u.setObject(1,agora);u.setString(2,job.getJob().name());u.executeUpdate();
                            }
                        }
                    }
                }
                c.commit();
            }
            if (devido) agendar(job);
        }
    }

    public void agendar(Job job) {
        executor.execute(() -> executar(job, null, null));
    }

    private void executar(Job job, UUID solicitacao, UUID usuario) {
        if (solicitacao != null && banco.queryForObject(
                "SELECT status FROM agendamento_solicitacao WHERE id=?",String.class,solicitacao).equals("FALHOU")) return;
        DisparoCarga.definir(solicitacao == null ? "AUTOMATICO" : "MANUAL", usuario, solicitacao);
        try {
            banco.update("UPDATE agendamento_rotina SET ultima_execucao=clock_timestamp() WHERE job=?", job.getJob().name());
            var nome=job.getJob().name();
            if (nome.equals("SINCRONIZAR_ESTOQUE_SEGREGADO") || nome.equals("EXCLUIR_PROCESSAMENTOS_ANTIGOS")) {
                try (var tentativa=TentativaCarga.iniciar(destino,nome,null,null)) {
                    try {
                        job.run();
                        try (var c=destino.getConnection()) {
                            c.setAutoCommit(false);
                            tentativa.publicar(c,null,null);
                            c.commit();
                            tentativa.confirmar();
                        }
                    } catch (Exception e) { tentativa.falhar(e); throw e; }
                }
            } else job.run();
            if (solicitacao != null) banco.update("""
                UPDATE agendamento_solicitacao SET status='CONCLUIDA',concluido_em=clock_timestamp() WHERE id=?
                """,solicitacao);
        } catch (Exception e) {
            if (solicitacao != null) banco.update("""
                UPDATE agendamento_solicitacao SET status='FALHOU',concluido_em=clock_timestamp(),mensagem=?
                WHERE id=?
                """,e.getClass().getSimpleName(),solicitacao);
            org.slf4j.LoggerFactory.getLogger(getClass()).error("Falha ao executar rotina {}",job.getJob(),e);
        } finally { DisparoCarga.limpar(); }
    }

    @Scheduled(fixedDelay = 5000)
    public void consumirSolicitacoes() {
        var pedidos=banco.query("""
            UPDATE agendamento_solicitacao s SET status='EM_EXECUCAO',iniciada_em=clock_timestamp()
            WHERE id IN (SELECT id FROM agendamento_solicitacao WHERE status='PENDENTE'
                ORDER BY solicitado_em FOR UPDATE SKIP LOCKED LIMIT 1)
            RETURNING id, agendamento_id, solicitado_por
            """,(rs,n)->new Pedido(rs.getObject("id",UUID.class),rs.getObject("agendamento_id",UUID.class),
                rs.getObject("solicitado_por",UUID.class)));
        for (var pedido:pedidos) {
            var rotina=banco.queryForObject("SELECT job FROM agendamento_rotina WHERE id=?",String.class,pedido.schedule());
            var job=configuracao.getObject().todasRotinas().stream()
                .filter(j->j.getJob().name().equals(rotina)).findFirst();
            if (job.isEmpty()) {
                banco.update("UPDATE agendamento_solicitacao SET status='FALHOU',concluido_em=now(),mensagem='Rotina indisponível' WHERE id=?",pedido.id());
                continue;
            }
            try { executor.execute(()->executar(job.get(),pedido.id(),pedido.usuario())); }
            catch (RuntimeException e) {
                banco.update("UPDATE agendamento_solicitacao SET status='FALHOU',concluido_em=now(),mensagem='Executor indisponível' WHERE id=?",pedido.id());
            }
        }
    }

    @Scheduled(fixedDelay = 60000)
    public void recuperarInterrompidos() throws Exception {
        var rotinas=banco.queryForList("""
            SELECT DISTINCT rotina FROM processamento
            WHERE status='INICIADO' AND executor_id IS NOT NULL
                AND atividade_em < now()-interval '2 minutes'
            """,String.class);
        for (var rotina:rotinas) {
            try (var c=destino.getConnection();var trava=c.prepareStatement("SELECT pg_try_advisory_xact_lock(hashtext(?))")) {
                c.setAutoCommit(false);
                trava.setString(1,"tentativa:"+rotina);
                try (var r=trava.executeQuery()) {
                    if (r.next() && r.getBoolean(1)) {
                        try (var s=c.prepareStatement("""
                            UPDATE processamento SET status='INTERROMPIDO',concluido_em=now(),
                                mensagem_erro='Execução interrompida'
                            WHERE rotina=? AND status='INICIADO' AND atividade_em < now()-interval '2 minutes'
                            """)) {s.setString(1,rotina);s.executeUpdate();}
                    }
                }
                c.commit();
            }
        }
        banco.update("""
            UPDATE agendamento_solicitacao s SET status='FALHOU',concluido_em=clock_timestamp(),
                mensagem='Disparo interrompido antes do início da tentativa'
            WHERE status='EM_EXECUCAO' AND iniciada_em < now()-interval '2 minutes'
                AND NOT EXISTS (SELECT 1 FROM processamento p WHERE p.solicitacao_id=s.id)
            """);
        banco.update("""
            UPDATE agendamento_solicitacao s SET status=CASE WHEN p.status='CONCLUIDO' THEN 'CONCLUIDA' ELSE 'FALHOU' END,
                concluido_em=p.concluido_em,mensagem=p.mensagem_erro
            FROM processamento p WHERE p.solicitacao_id=s.id AND s.status='EM_EXECUCAO' AND p.status<>'INICIADO'
            """);
    }

    private record Pedido(UUID id,UUID schedule,UUID usuario) {}
}
