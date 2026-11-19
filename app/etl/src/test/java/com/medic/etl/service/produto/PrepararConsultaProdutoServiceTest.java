package com.medic.etl.service.produto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrepararConsultaProdutoServiceTest {

    private final PrepararConsultaProdutoService service = new PrepararConsultaProdutoService();

    @Test
    void shouldBuildUfxAndS00QueriesWithTrimmedCompanyCodes() {
        var consultas = service.montarConsultas();

        assertTrue(consultas.consultaUfx().contains("trim('01') AS CodEmpresa"));
        assertTrue(consultas.consultaUfx().contains("trim('03') AS CodEmpresa"));
        assertTrue(consultas.consultaUfx().contains("trim('04') AS CodEmpresa"));
        assertTrue(consultas.consultaUfx().contains("trim('05') AS CodEmpresa"));
        assertTrue(consultas.consultaUfx().contains("trim('06') AS CodEmpresa"));
        assertTrue(consultas.consultaUfx().contains("trim('13') AS CodEmpresa"));
        assertFalse(consultas.consultaUfx().contains("trim('01,03,04,05,06,13') AS CodEmpresa"));
        assertEquals(6L, consultas.consultaUfx().lines().filter(line -> line.contains("FROM SYSADM.VETEPU AS PU")).count());
        assertEquals(6L, consultas.consultaUfx().lines().filter(line -> line.contains("JOIN SYSADM.VETEPR01 AS PR")).count());
        assertEquals(6L, consultas.consultaUfx().lines().filter(line -> line.contains("PU.PUCDUS = ")).count());
        assertEquals(6L, consultas.consultaUfx().lines().filter(line -> line.contains("PU.PUVRCM AS CustoMedio")).count());
        assertEquals(3L, consultas.consultaUfx().lines().filter(line -> line.contains("PR.PRVRCM AS CustoMedio")).count());
        assertTrue(consultas.consultaUfx().contains("trim('07') AS CodEmpresa"));
        assertTrue(consultas.consultaUfx().contains("FROM SYSADM.VETEPR10 AS PR"));
        assertTrue(consultas.consultaS00().contains("trim('12') AS CodEmpresa"));
        assertTrue(consultas.consultaS00().contains("trim('10') AS CodEmpresa"));
        assertTrue(consultas.consultaS00().contains("FROM SYSADM.VETEPR10 AS PR"));
        assertEquals(11L, consultas.consultaS00().lines().filter(line -> line.contains("PR.PRVRCM AS CustoMedio")).count());
        assertFalse(consultas.consultaS00().contains("VETEPU"));
        assertFalse(consultas.consultaUfx().contains("'07 ' AS CodEmpresa"));
        assertFalse(consultas.consultaS00().contains("'12 ' AS CodEmpresa"));
    }
}
