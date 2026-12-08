package com.medic.web.controller.config.schedule;

import com.medic.web.dto.config.schedule.ScheduleResponseDTO;
import com.medic.web.model.config.schedule.ScheduleJob;
import com.medic.web.model.usuario.UsuarioModel;
import com.medic.web.service.config.schedule.ManutencaoScheduleService;
import com.medic.web.support.FixedAuthenticationPrincipalResolver;
import com.medic.web.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ScheduleControllerTest {

    private final ManutencaoScheduleService service = mock(ManutencaoScheduleService.class);
    private WebTestClient client;
    private UsuarioModel user;

    @BeforeEach
    void setUp() {

        user = TestDataFactory.usuarioModel();
        client = WebTestClient.bindToController(new ScheduleController(service))
                .argumentResolvers(configurer -> configurer.addCustomResolver(new FixedAuthenticationPrincipalResolver(user)))
                .build();
    }

    @Test
    void shouldListSchedules() {

        var response = scheduleResponse();
        when(service.listSchedules()).thenReturn(Flux.fromIterable(List.of(response)));

        client.get()
                .uri("/schedule/get")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBodyList(ScheduleResponseDTO.class)
                .hasSize(1)
                .contains(response);

        verify(service).listSchedules();
    }

    @Test
    void shouldUpdateSchedule() {

        UUID scheduleId = UUID.randomUUID();
        var response = scheduleResponse();
        when(service.atualizar(scheduleId, "0 0 * * * *", user.getId())).thenReturn(Mono.just(response));

        client.put()
                .uri("/schedule/update/" + scheduleId + "?cron=0 0 * * * *")
                .exchange()
                .expectStatus().isOk();

        verify(service).atualizar(scheduleId, "0 0 * * * *", user.getId());
    }

    @Test
    void shouldEnableSchedule() {

        UUID scheduleId = UUID.randomUUID();
        var response = scheduleResponse();
        when(service.enable(scheduleId, user.getId())).thenReturn(Mono.just(response));

        client.put()
                .uri("/schedule/enable/" + scheduleId)
                .exchange()
                .expectStatus().isOk();

        verify(service).enable(scheduleId, user.getId());
    }

    @Test
    void shouldDisableSchedule() {

        UUID scheduleId = UUID.randomUUID();
        var response = scheduleResponse();
        when(service.disable(scheduleId, user.getId())).thenReturn(Mono.just(response));

        client.put()
                .uri("/schedule/disable/" + scheduleId)
                .exchange()
                .expectStatus().isOk();

        verify(service).disable(scheduleId, user.getId());
    }

    private static ScheduleResponseDTO scheduleResponse() {

        return new ScheduleResponseDTO(
                UUID.randomUUID(),
                ScheduleJob.SINCRONIZAR_ESTOQUE_SEGREGADO,
                "0 0 * * * *",
                true,
                Instant.now()
        );
    }
}
