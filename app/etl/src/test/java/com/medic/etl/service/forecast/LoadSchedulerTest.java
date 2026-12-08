package com.medic.etl.service.forecast;

import com.medic.etl.config.schedule.*;
import com.medic.etl.model.schedule.ScheduleJob;
import com.medic.etl.service.schedule.job.Job;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.*;
import org.springframework.jdbc.core.*;
import java.util.*;
import java.util.concurrent.Executor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class LoadSchedulerTest {
    private final JdbcTemplate db=mock(JdbcTemplate.class);
    private final DynamicSchedulingConfig config=mock(DynamicSchedulingConfig.class);
    @SuppressWarnings("unchecked")
    private final ObjectProvider<DynamicSchedulingConfig> provider=mock(ObjectProvider.class);

    private ExecucaoRotinaService service(JdbcLoadFixture fixture,Job job,Executor executor) {
        when(provider.getObject()).thenReturn(config);
        when(config.todasRotinas()).thenReturn(List.of(job));
        return new ExecucaoRotinaService(fixture.destination,db,executor,provider);
    }
    private Job job(ScheduleJob name) {
        var job=mock(Job.class);when(job.getJob()).thenReturn(name);return job;
    }

    @Test void cronDisparaSomenteOcorrenciasDevidasEAtivas() throws Exception {
        for(var active:List.of(true,false)) for(var due:List.of(true,false)) {
            var fixture=new JdbcLoadFixture();fixture.activeSchedule=active;fixture.due=due;
            var job=job(ScheduleJob.DEMANDA_UFX);
            var service=service(fixture,job,Runnable::run);
            service.verificarAgendamentos();
            verify(job,times(active && due ? 1:0)).run();
            assertNull(DisparoCarga.atual());
        }
        var fixture=new JdbcLoadFixture();
        service(fixture,job(ScheduleJob.DEMANDA_UFX),Runnable::run).verificarAgendamentos();
    }

    @Test void rotinasDiretasRegistramSucessoEFalha() throws Exception {
        for(var type:List.of(ScheduleJob.SINCRONIZAR_ESTOQUE_SEGREGADO,ScheduleJob.EXCLUIR_PROCESSAMENTOS_ANTIGOS)) {
            var fixture=new JdbcLoadFixture();var job=job(type);
            service(fixture,job,Runnable::run).agendar(job);
            assertTrue(fixture.statements.stream().anyMatch(s->s.contains("status='CONCLUIDO'")));
            var failure=new JdbcLoadFixture();var bad=job(type);doThrow(new IllegalStateException()).when(bad).run();
            service(failure,bad,Runnable::run).agendar(bad);
            assertTrue(failure.statements.stream().anyMatch(s->s.contains("status='FALHOU'")));
        }
    }

    @Test @SuppressWarnings({"unchecked","rawtypes"})
    void pedidosManuaisSaemDaFilaUmaVezERegistramResultado() throws Exception {
        var fixture=new JdbcLoadFixture();
        var pending=UUID.randomUUID();var schedule=UUID.randomUUID();var user=UUID.randomUUID();
        when(db.query(anyString(),any(RowMapper.class))).thenAnswer(i-> {
            var rs=mock(java.sql.ResultSet.class);
            when(rs.getObject("id",UUID.class)).thenReturn(pending);
            when(rs.getObject("schedule_id",UUID.class)).thenReturn(schedule);
            when(rs.getObject("solicitado_por",UUID.class)).thenReturn(user);
            return List.of(((RowMapper)i.getArgument(1)).mapRow(rs,0));
        });
        when(db.queryForObject(anyString(),eq(String.class),any())).thenAnswer(i->
            ((String)i.getArgument(0)).contains("SELECT status") ? "EM_EXECUCAO" : "DEMANDA_UFX");
        var job=job(ScheduleJob.DEMANDA_UFX);
        var service=service(fixture,job,Runnable::run);
        service.consumirSolicitacoes();verify(job).run();
        verify(db).update(contains("status='CONCLUIDA'"),eq(pending));
        doThrow(new IllegalStateException()).when(job).run();
        service.consumirSolicitacoes();
        verify(db).update(contains("status='FALHOU'"),anyString(),eq(pending));
        when(config.todasRotinas()).thenReturn(List.of());
        service.consumirSolicitacoes();
        verify(db).update(contains("Rotina indisponível"),eq(pending));
        service(fixture,job,r->{throw new java.util.concurrent.RejectedExecutionException();}).consumirSolicitacoes();
        verify(db).update(contains("Executor indisponível"),eq(pending));
        when(db.queryForObject(contains("SELECT status"),eq(String.class),any())).thenReturn("FALHOU");
        clearInvocations(job);
        service(fixture,job,Runnable::run).consumirSolicitacoes();verify(job,never()).run();
    }

    @Test void recuperacaoConfirmaTravaAntesDeInterromper() throws Exception {
        when(db.queryForList(anyString(),eq(String.class))).thenReturn(List.of("DEMANDA_UFX"));
        for(boolean free:List.of(true,false)) {
            var fixture=new JdbcLoadFixture();fixture.lockedRecovery=free;
            service(fixture,job(ScheduleJob.DEMANDA_UFX),Runnable::run).recuperarInterrompidos();
            assertEquals(free,fixture.statements.stream().anyMatch(s->s.contains("mensagem_erro='Execução interrompida'")));
        }
    }

    @Test void registroDasCargasIdentificaFontesECategoriasSemCronFixo() throws Exception {
        var fixture=new JdbcLoadFixture();
        var environment=new StandardEnvironment();
        environment.getPropertySources().addFirst(new MapPropertySource("test",Map.of(
            "MYSQL_IND_HOST","127.0.0.1","MYSQL_IND_PORT","1","MYSQL_IND_DATABASE","teste",
            "MYSQL_IND_USER","teste","MYSQL_IND_PASSWORD","teste")));
        var scheduler=new AgendamentoForecastV2(fixture.destination,fixture.source,fixture.source,environment,Runnable::run);
        assertEquals(14,scheduler.jobs().size());
        for(var job:scheduler.jobs()) {
            if(job.getJob().name().endsWith("_IND") || job.getJob()==ScheduleJob.ESTOQUE_IND_INTERNO) {
                assertThrows(IllegalStateException.class,job::run);
            } else job.run();
        }
    }
}
