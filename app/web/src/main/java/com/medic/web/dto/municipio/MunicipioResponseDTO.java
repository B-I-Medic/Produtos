package com.medic.web.dto.municipio;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MunicipioResponseDTO(

        UUID id,
        String descricao,
        String codigoIbge,
        String estado
) {
}
