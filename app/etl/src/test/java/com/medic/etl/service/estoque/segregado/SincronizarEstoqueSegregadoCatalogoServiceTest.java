package com.medic.etl.service.estoque.segregado;

import com.medic.etl.dto.catalogo.EstoqueSegregadoCatalogoItemDTO;
import com.medic.etl.dto.catalogo.OrigemEstoqueSegregado;
import com.medic.etl.repository.catalogo.EstoqueSegregadoCatalogoOrigemRepository;
import com.medic.etl.repository.catalogo.EstoqueSegregadoCatalogoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SincronizarEstoqueSegregadoCatalogoServiceTest {

    private final EstoqueSegregadoCatalogoOrigemRepository origem = mock(EstoqueSegregadoCatalogoOrigemRepository.class);
    private final EstoqueSegregadoCatalogoRepository catalogo = mock(EstoqueSegregadoCatalogoRepository.class);
    private final SincronizarEstoqueSegregadoCatalogoService service =
            new SincronizarEstoqueSegregadoCatalogoService(origem, catalogo);

    @Test
    void shouldCollectUfxAndS00ItemsAndReconcileOneSnapshot() {
        OrigemEstoqueSegregado ufx = empresa(" uFx ");
        OrigemEstoqueSegregado s00 = empresa("s00");
        var itemUfx = new EstoqueSegregadoCatalogoItemDTO(ufx.id(), 10, "UFX item");
        var itemS00 = new EstoqueSegregadoCatalogoItemDTO(s00.id(), 20, "S00 item");
        when(catalogo.listarOrigensDoSegregado()).thenReturn(List.of(ufx, s00));
        when(origem.consultarUfx(ufx)).thenReturn(List.of(itemUfx));
        when(origem.consultarS00(s00)).thenReturn(List.of(itemS00));

        service.sincronizar();

        verify(catalogo).reconciliar(Map.of(ufx.id(), List.of(itemUfx), s00.id(), List.of(itemS00)));
    }

    @Test
    void shouldReconcileAnEmptySnapshotWhenThereAreNoEligibleCompanies() {
        when(catalogo.listarOrigensDoSegregado()).thenReturn(List.of());

        service.sincronizar();

        verify(catalogo).reconciliar(Map.of());
    }

    @Test
    void shouldRejectCompaniesWithoutSupportedSourceAndSkipReconciliation() {
        OrigemEstoqueSegregado empresa = empresa(null);
        when(catalogo.listarOrigensDoSegregado()).thenReturn(List.of(empresa));

        assertEquals("Viman sem consulta de estoque segregado: null",
                assertThrows(IllegalStateException.class, service::sincronizar).getMessage());

        verify(catalogo, never()).reconciliar(org.mockito.ArgumentMatchers.anyMap());
    }

    private OrigemEstoqueSegregado empresa(String viman) {
        return new OrigemEstoqueSegregado(UUID.randomUUID(), viman, "01");
    }
}
