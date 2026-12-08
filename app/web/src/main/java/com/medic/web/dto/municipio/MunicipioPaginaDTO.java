package com.medic.web.dto.municipio;

import com.medic.web.dto.pagina.PaginaRequestDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MunicipioPaginaDTO extends PaginaRequestDTO {

    private String descricao;
    private String estado;

    @Schema(example = "descricao", allowableValues = {"descricao", "estado"})
    @Pattern(regexp = "(?i)^(descricao|estado)$",
            message = "Campo inválido para ordenação de municípios")
    private String ordenarPor;

    @Schema(example = "ASC", allowableValues = {"ASC", "DESC"})
    @Pattern(regexp = "(?i)^(ASC|DESC)$", message = "A direção da ordenação deve ser ASC ou DESC")
    private String direcaoOrdenacao;
}
