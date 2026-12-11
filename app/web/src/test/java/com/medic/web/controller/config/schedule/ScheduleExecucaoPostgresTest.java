package com.medic.web.controller.config.schedule;

import com.medic.web.support.FixedAuthenticationPrincipalResolver;
import com.medic.web.support.TestDataFactory;
import io.r2dbc.spi.ConnectionFactories;
import io.r2dbc.spi.ConnectionFactoryOptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.web.reactive.server.WebTestClient;
import java.util.UUID;
import static io.r2dbc.spi.ConnectionFactoryOptions.*;

@EnabledIfEnvironmentVariable(named="PRODUTOS_SCHEDULE_TEST_PASSWORD",matches=".+")
class ScheduleExecucaoPostgresTest {
    private final DatabaseClient banco=DatabaseClient.create(ConnectionFactories.get(ConnectionFactoryOptions.builder()
        .option(DRIVER,"postgresql").option(HOST,"127.0.0.1").option(PORT,Integer.parseInt(System.getenv().getOrDefault("PRODUTOS_TEST_DB_PORT","5432"))).option(DATABASE,"produto")
        .option(USER,"app-web-dev").option(PASSWORD,System.getenv("PRODUTOS_SCHEDULE_TEST_PASSWORD")).build()));
    private final WebTestClient http=WebTestClient.bindToController(new ScheduleExecucaoController(banco))
        .argumentResolvers(c->c.addCustomResolver(new FixedAuthenticationPrincipalResolver(TestDataFactory.usuarioModel())))
        .build();

    @Test
    void listaSituacaoDasRotinasECalculaProximaExecucao() {
        http.get().uri("/schedule/execucoes").exchange().expectStatus().isOk()
            .expectBody().jsonPath("$.length()").isEqualTo(9);
    }

    @Test
    void consultaHistoricoPaginatedEValidaOrdenacao() {
        var id=banco.sql("SELECT id FROM agendamento_rotina WHERE job='DEMANDA'")
            .map((r,m)->r.get("id",UUID.class)).one().block();
        http.get().uri("/schedule/"+id+"/processamentos?ordenarPor=inicio&direcaoOrdenacao=DESC")
            .exchange().expectStatus().isOk().expectBody().jsonPath("$.pagina").isArray();
        http.get().uri("/schedule/"+id+"/processamentos?ordenarPor=inicio")
            .exchange().expectStatus().isBadRequest();
        http.get().uri("/schedule/"+id+"/processamentos?tamanhoPagina=0")
            .exchange().expectStatus().isBadRequest();
    }

    @Test
    void rejeitaRotinaESolicitacaoInexistentesCom404() {
        http.post().uri("/schedule/"+UUID.randomUUID()+"/executar").exchange().expectStatus().isNotFound();
        http.get().uri("/schedule/solicitacoes/"+UUID.randomUUID()).exchange().expectStatus().isNotFound();
    }
}
