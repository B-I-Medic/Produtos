package com.medic.etl.support;

import com.medic.etl.dto.catalogo.EstoqueSegregadoCatalogoDTO;
import com.medic.etl.model.processamento.Processamento;

import java.util.UUID;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static Processamento processamento() {
        Processamento processamento = new Processamento();
        processamento.setId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        return processamento;
    }

    public static EstoqueSegregadoCatalogoDTO estoqueSegregadoCatalogo(String viman, String codEmpresa, String codIBGE, String codSegregado) {
        EstoqueSegregadoCatalogoDTO catalogo = new EstoqueSegregadoCatalogoDTO();
        catalogo.setViman(viman);
        catalogo.setCodEmpresa(codEmpresa);
        catalogo.setCodIBGE(codIBGE);
        catalogo.setCodSegregado(codSegregado);
        return catalogo;
    }

}
