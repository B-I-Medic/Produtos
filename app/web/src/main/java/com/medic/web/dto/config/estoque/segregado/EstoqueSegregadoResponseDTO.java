package com.medic.web.dto.config.estoque.segregado;

import com.medic.web.model.empresa.Viman;
import com.medic.web.dto.municipio.MunicipioResponseDTO;

import java.util.UUID;

public record EstoqueSegregadoResponseDTO(

        UUID id,
        int codSegregado,
        String descricao,
        boolean ativo,
        Empresa empresa,
        MunicipioResponseDTO municipio,
        boolean temSaldoElegivel,
        Situacao situacao
) {
    public record Empresa(UUID id, String descricao, Viman viman, String codigoEmpresa) {
    }

    public enum Situacao { SEM_MUNICIPIO, VINCULADO }
}
