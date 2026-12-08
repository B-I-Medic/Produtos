package com.medic.etl.dto.catalogo;

import java.util.UUID;

public record OrigemEstoqueSegregado(UUID id, String fonte, String codigoEmpresa) {
}
