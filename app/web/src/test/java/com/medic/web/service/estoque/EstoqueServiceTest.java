package com.medic.web.service.estoque;

import com.medic.web.dto.config.estoque.segregado.EstoqueSegregadoCatalogoUpdateDTO;
import com.medic.web.repository.municipio.MunicipioRepository;
import com.medic.web.repository.config.estoque.segregado.EstoqueSegregadoRepository;
import com.medic.web.service.config.estoque.ManutencaoEstoqueSegregadoService;
import com.medic.web.support.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EstoqueServiceTest {

    @Mock
    private EstoqueSegregadoRepository estoqueSegregadoRepository;
    @Mock
    private MunicipioRepository municipioRepository;

    @InjectMocks
    private ManutencaoEstoqueSegregadoService estoqueSegregadoService;

    @Test
    void shouldAssignMunicipality() {
        verificarVinculo(1);
    }

    @Test
    void shouldRejectUnavailableLocation() {
        verificarVinculo(0);
    }

    private void verificarVinculo(int alterados) {
        var model = TestDataFactory.estoqueSegregadoModel();
        var municipio = TestDataFactory.municipioModel();
        var userId = UUID.randomUUID();
        var dto = new EstoqueSegregadoCatalogoUpdateDTO(municipio.getId());

        when(estoqueSegregadoRepository.findById(model.getId())).thenReturn(Mono.just(model));
        when(municipioRepository.findById(municipio.getId())).thenReturn(Mono.just(municipio));
        when(estoqueSegregadoRepository.vincularMunicipio(
                eq(model.getId()), eq(municipio.getCodIbge()), eq(userId), any()))
                .thenReturn(Mono.just(alterados));

        var resultado = StepVerifier.create(estoqueSegregadoService.update(model.getId(), dto, userId));
        if (alterados == 1) {
            resultado.verifyComplete();
        } else {
            resultado.expectErrorMessage("Local indisponível para vínculo").verify();
        }
        verify(estoqueSegregadoRepository).vincularMunicipio(
                eq(model.getId()), eq(municipio.getCodIbge()), eq(userId), any());
    }
}
