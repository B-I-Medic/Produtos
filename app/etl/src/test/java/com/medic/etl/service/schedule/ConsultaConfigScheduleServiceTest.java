package com.medic.etl.service.schedule;

import com.medic.etl.model.schedule.ScheduleJob;
import com.medic.etl.model.schedule.ScheduleModel;
import com.medic.etl.repository.schedule.ScheduleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultaConfigScheduleServiceTest {

    @Mock
    private ScheduleRepository repository;

    @InjectMocks
    private ConsultaConfigScheduleService service;

    @Test
    void shouldReturnCronWhenActiveScheduleExists() {

        var model = new ScheduleModel();
        model.setCron("0 0 * * * *");

        when(repository.findByJobAndAtivoTrue(ScheduleJob.EXCLUIR_PROCESSAMENTOS_ANTIGOS))
                .thenReturn(Optional.of(model));

        assertEquals(Optional.of("0 0 * * * *"), service.getCron(ScheduleJob.EXCLUIR_PROCESSAMENTOS_ANTIGOS));
    }

    @Test
    void shouldReturnEmptyWhenActiveScheduleDoesNotExist() {

        when(repository.findByJobAndAtivoTrue(ScheduleJob.SINCRONIZAR_ESTOQUE_SEGREGADO))
                .thenReturn(Optional.empty());

        assertTrue(service.getCron(ScheduleJob.SINCRONIZAR_ESTOQUE_SEGREGADO).isEmpty());
    }
}
