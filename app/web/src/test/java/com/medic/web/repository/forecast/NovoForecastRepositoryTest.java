package com.medic.web.repository.forecast;

import com.medic.web.dto.forecast.NovoForecastDTO.*;
import com.medic.web.dto.forecast.NovoForecastDTO;
import com.medic.web.controller.forecast.NovoForecastController;
import com.medic.web.support.ReactiveDatabaseStub;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class NovoForecastRepositoryTest {
    private final ReactiveDatabaseStub db=new ReactiveDatabaseStub();
    private final NovoForecastRepository repository=new NovoForecastRepository(db.client);

    private Map<String,Object> item() {
        var values=new HashMap<String,Object>();
        values.put("total",21L);
        values.put("cod_ibge","3550308");
        values.put("municipio","São Paulo");
        values.put("anvisa","123");
        values.put("unidade_estoque","UN");
        values.put("cnpj_titular","12345678000199");
        values.put("empresa","Empresa");
        values.put("codigo_produto","P1");
        values.put("estoque_total",new BigDecimal("10"));
        values.put("demanda",new BigDecimal("12.5"));
        values.put("necessidade",new BigDecimal("-2.5"));
        return values;
    }

    @Test void filtraAntesDePaginarEMapeiaTotaisExatos() {
        db.row(item());
        var filtros=new Filtros(List.of("3550308"),List.of("123"),List.of("P1"));
        var page=repository.listarGrupos(filtros,2,20,Ordenacao.MUNICIPIO,Direcao.DESC).block();
        assertEquals(21,page.quantidadeRegistros());
        assertEquals(2,page.quantidadePaginas());
        assertEquals(new BigDecimal("-2.5"),page.pagina().getFirst().necessidade());
        assertEquals(List.of("3550308"),db.bindings.get("municipios"));
        assertEquals(List.of("P1"),db.bindings.get("produtos"));
        assertEquals(20L,db.bindings.get("deslocamento"));
        assertTrue(db.sql().contains("codigo_produto IN (:produtos)"));
        assertTrue(db.sql().contains("ORDER BY municipio DESC"));
        assertThrows(IllegalArgumentException.class,()->repository.listarGrupos(filtros,1,20,null,Direcao.ASC));
        assertThrows(IllegalArgumentException.class,()->repository.listarGrupos(filtros,1,20,Ordenacao.MUNICIPIO,null));
    }

    @Test void mantemContagemForaDaPaginaENaoImpoeOrdem() {
        var values=item();values.remove("cod_ibge");db.row(values);
        var page=repository.listarGrupos(new Filtros(null,null,null),100,20,null,null).block();
        assertEquals(21,page.quantidadeRegistros());
        assertTrue(page.pagina().isEmpty());
        assertFalse(db.sql().contains("ORDER BY"));
    }

    @Test void combinaAnvisaAusentePresentesERegistrosExplicitos() {
        for(var selection:List.of(List.<String>of(),List.of(NovoForecastDTO.SEM_ANVISA),
                List.of(NovoForecastDTO.COM_ANVISA),List.of(NovoForecastDTO.COM_ANVISA,NovoForecastDTO.SEM_ANVISA),
                List.of(NovoForecastDTO.SEM_ANVISA,"123"))) {
            var values=item();values.remove("anvisa");values.remove("unidade_estoque");db.row(values);
            var page=repository.listarGrupos(new Filtros(List.of(),selection,List.of()),1,20,null,null).block();
            assertEquals(NovoForecastDTO.SEM_ANVISA,page.pagina().getFirst().anvisaChave());
            if(selection.equals(List.of(NovoForecastDTO.COM_ANVISA)))assertTrue(db.sql().contains("anvisa IS NOT NULL"));
            if(selection.equals(List.of(NovoForecastDTO.SEM_ANVISA)))assertTrue(db.sql().contains("anvisa IS NULL"));
        }
    }

    @Test void expansoesUsamSomenteOGrupoSelecionado() {
        var values=item();values.put("descricoes_produto",new String[]{"Produto"});db.row(values);
        var controller=new NovoForecastController(repository);
        assertEquals(1,controller.listarGrupos(new Filtros(null,null,null),1,20,null,null).block().pagina().size());
        assertEquals(1,controller.listarEmpresas(new Filtros(null,null,null),"3550308","123","UN").block().size());
        assertEquals("123",db.bindings.get("anvisaGrupo"));
        assertEquals(1,controller.listarProdutos(new Filtros(null,null,null),"3550308","SEM_ANVISA","SEM_UNIDADE","12345678000199").block().size());
        assertNull(db.bindings.get("anvisaGrupo"));
        assertNull(db.bindings.get("unidadeGrupo"));
        assertEquals("12345678000199",db.bindings.get("cnpj"));
        values.remove("descricoes_produto");db.row(values);
        assertTrue(repository.listarProdutos(new Filtros(null,null,null),"3550308","123","UN","12345678000199").blockFirst().descricoes().isEmpty());
    }

    @Test void indicadoresCalculamBlocosTendenciaEAprovadosDiarios() {
        var values=item();
        var data=LocalDate.of(2026,12,8);
        values.put("data_referencia",data);
        values.put("possui_aprovados_diarios",true);
        values.put("bloco1",new BigDecimal("10"));
        values.put("bloco2",new BigDecimal("20"));
        values.put("bloco3",new BigDecimal("30"));
        values.put("aprovados",new BigDecimal("5"));
        values.put("aprovados_7_dias",new BigDecimal("2"));
        values.put("datas",new String[]{"2026-12-09"});
        values.put("quantidades",new BigDecimal[]{new BigDecimal("2")});
        db.row(values);
        var result=repository.indicadores("3550308","123","UN","12345678000199","P1").block();
        assertEquals(new BigDecimal("10"),result.tendenciaPorBloco());
        assertEquals(3,result.consumo().size());
        assertEquals(new BigDecimal("2"),result.aprovados7Dias());
        assertEquals(1,result.agenda7Dias().size());
        values.put("possui_aprovados_diarios",false);values.remove("datas");db.row(values);
        result=repository.indicadores("3550308","123","UN","12345678000199","P1").block();
        assertNull(result.aprovados7Dias());
        values.remove("data_referencia");db.row(values);
        assertNull(repository.indicadores("3550308","123","UN","12345678000199","P1").block().dataReferencia());
        db.data.clear();
        assertThrows(com.medic.web.exception.type.NotFoundException.class,()->repository.indicadores("3550308","123","UN","12345678000199","P1").block());
    }

    @Test void informaCargasMesmoSemDataPublicada() {
        var values=new HashMap<String,Object>();
        values.put("fonte","S00");values.put("consulta","SEGREGADO");db.row(values);
        var controller=new NovoForecastController(repository);
        assertEquals(1,controller.cargas().block().size());
        values.put("referencia_em",OffsetDateTime.now());values.put("concluida_em",OffsetDateTime.now());
        values.put("data_referencia",LocalDate.now());db.row(values);
        assertNotNull(repository.cargas().blockFirst().concluidaEm());
    }
}
