package com.medic.web.controller.estoque;

import com.medic.web.controller.config.estoque.EstoqueSegregadoCatalogoController;
import com.medic.web.dto.config.estoque.segregado.EstoqueSegregadoCatalogoUpdateDTO;
import com.medic.web.dto.config.estoque.segregado.EstoqueSegregadoPaginaDTO;
import com.medic.web.dto.pagina.PaginaResponseDTO;
import com.medic.web.model.usuario.UsuarioModel;
import com.medic.web.service.config.estoque.ConsultaEstoqueSegregadoService;
import com.medic.web.service.config.estoque.ManutencaoEstoqueSegregadoService;
import com.medic.web.support.FixedAuthenticationPrincipalResolver;
import com.medic.web.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EstoqueControllerTest {

    private final ManutencaoEstoqueSegregadoService segregadoService = mock(ManutencaoEstoqueSegregadoService.class);
    private final ConsultaEstoqueSegregadoService consultaService = mock(ConsultaEstoqueSegregadoService.class);
    private WebTestClient segregadoClient;
    private UsuarioModel user;

    @BeforeEach
    void setUp() {

        user = TestDataFactory.usuarioModel();

        segregadoClient = WebTestClient.bindToController(new EstoqueSegregadoCatalogoController(segregadoService, consultaService))
                .argumentResolvers(configurer -> configurer.addCustomResolver(new FixedAuthenticationPrincipalResolver(user)))
                .build();
    }

    @Test
    void shouldListAllLocationsByDefault() {
        when(consultaService.getPage(isNull(), any())).thenAnswer(invocation -> {
            EstoqueSegregadoPaginaDTO filtro = invocation.getArgument(1);
            assertEquals(EstoqueSegregadoPaginaDTO.Visao.TODOS, filtro.getVisao());
            return Mono.just(new PaginaResponseDTO<>(List.of(), 0, 0));
        });

        segregadoClient.get()
                .uri("/estoque/segregado/get/paginado?numeroPagina=1&tamanhoPagina=10")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.quantidadeRegistros").isEqualTo(0);
    }

    @Test
    void shouldUpdateEstoqueSegregado() {

        var dto = new EstoqueSegregadoCatalogoUpdateDTO(TestDataFactory.municipioModel().getId());
        UUID id = UUID.randomUUID();
        when(segregadoService.update(id, dto, user.getId())).thenReturn(Mono.empty());

        segregadoClient.put()
                .uri("/estoque/segregado/" + id + "/municipio")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isNoContent();

        verify(segregadoService).update(id, dto, user.getId());
    }

}
