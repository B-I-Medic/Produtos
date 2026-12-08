package com.medic.etl.service.schedule;

import com.medic.etl.model.schedule.ScheduleJob;
import com.medic.etl.repository.schedule.ScheduleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RegistrarExecucaoScheduleServiceTest {

    @Mock
    private ScheduleRepository repository;

    @Test
    void shouldRegisterCurrentExecutionInstantForJob() {

        var service = new RegistrarExecucaoScheduleService(repository);
        service.registrarInicio(ScheduleJob.SINCRONIZAR_ESTOQUE_SEGREGADO);

        var jobCaptor = ArgumentCaptor.forClass(ScheduleJob.class);
        var instantCaptor = ArgumentCaptor.forClass(Instant.class);

        verify(repository).atualizarUltimaExecucao(jobCaptor.capture(), instantCaptor.capture());

        assertEquals(ScheduleJob.SINCRONIZAR_ESTOQUE_SEGREGADO, jobCaptor.getValue());
        assertNotNull(instantCaptor.getValue());
    }
}
