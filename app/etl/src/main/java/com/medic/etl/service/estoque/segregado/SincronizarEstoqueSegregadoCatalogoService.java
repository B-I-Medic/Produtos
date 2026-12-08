
package com.medic.etl.service.estoque.segregado;

import com.medic.etl.dto.catalogo.EstoqueSegregadoCatalogoItemDTO;
import com.medic.etl.dto.catalogo.OrigemEstoqueSegregado;
import com.medic.etl.repository.catalogo.EstoqueSegregadoCatalogoOrigemRepository;
import com.medic.etl.repository.catalogo.EstoqueSegregadoCatalogoRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class SincronizarEstoqueSegregadoCatalogoService {

    private final EstoqueSegregadoCatalogoOrigemRepository origemRepository;
    private final EstoqueSegregadoCatalogoRepository catalogoRepository;

    public SincronizarEstoqueSegregadoCatalogoService(EstoqueSegregadoCatalogoOrigemRepository origemRepository,
                                                       EstoqueSegregadoCatalogoRepository catalogoRepository) {
        this.origemRepository = origemRepository;
        this.catalogoRepository = catalogoRepository;
    }

    public void sincronizar() {

        List<OrigemEstoqueSegregado> empresas = catalogoRepository.listarOrigensDoSegregado();
        Map<UUID, List<EstoqueSegregadoCatalogoItemDTO>> snapshot = new LinkedHashMap<>();

        for (OrigemEstoqueSegregado empresa : empresas) {
            List<EstoqueSegregadoCatalogoItemDTO> itens = consultarOrigem(empresa);
            snapshot.put(empresa.id(), new ArrayList<>(itens));
        }

        catalogoRepository.reconciliar(snapshot);
    }

    private List<EstoqueSegregadoCatalogoItemDTO> consultarOrigem(OrigemEstoqueSegregado empresa) {

        String viman = empresa.fonte() == null ? "" : empresa.fonte().trim().toUpperCase(Locale.ROOT);

        return switch (viman) {
            case "UFX" -> origemRepository.consultarUfx(empresa);
            case "S00" -> origemRepository.consultarS00(empresa);
            default -> throw new IllegalStateException(
                    "Viman sem consulta de estoque segregado: " + empresa.fonte()
            );
        };
    }
}
