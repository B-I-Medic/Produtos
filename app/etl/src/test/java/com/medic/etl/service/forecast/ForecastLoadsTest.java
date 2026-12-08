package com.medic.etl.service.forecast;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.*;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class ForecastLoadsTest {
    @ParameterizedTest @ValueSource(strings={"UFX","S00","IND"})
    void publicaProdutosSomenteAposExtracaoValida(String source) throws Exception {
        var f=new JdbcLoadFixture();f.rows=1001;
        CarregarCadastroProduto.executarCarga(f.destination,f.source,source);
        verify(f.data).commit();
        assertEquals(1001,f.batches.size());
        assertEquals(source.equals("IND")?"dbrnv.erpr01ms":"SYSADM.VETEPR01",f.batches.getFirst().get(1));
        assertTrue(f.statements.stream().anyMatch(s->s.contains("INATIVAR")||s.contains("SET ativo = false")));
    }

    @Test void rejeitaProdutosSemMapaForaDoMapaOuExtracaoVazia() throws Exception {
        var empty=new JdbcLoadFixture();empty.rows=0;
        assertThrows(SQLException.class,()->CarregarCadastroProduto.executarCarga(empty.destination,empty.source,"UFX"));
        verify(empty.data).rollback();
        var outside=new JdbcLoadFixture();outside.values.put("cadastro_origem","99");
        assertThrows(SQLException.class,()->CarregarCadastroProduto.executarCarga(outside.destination,outside.source,"UFX"));
        var noMap=new JdbcLoadFixture();noMap.mapped=false;
        assertThrows(SQLException.class,()->CarregarCadastroProduto.executarCarga(noMap.destination,noMap.source,"UFX"));
        assertThrows(IllegalArgumentException.class,()->CarregarCadastroProduto.executarCarga(empty.destination,empty.source,"OUTRA"));
        assertThrows(IllegalArgumentException.class,()->CarregarCadastroProduto.executarCarga(empty.destination,empty.source));
    }

    @ParameterizedTest @ValueSource(strings={"UFX","S00","IND"})
    void custosPublicamEmLotesERegistramReferencia(String source) throws Exception {
        var f=new JdbcLoadFixture();f.rows=1001;
        CarregarCustoMedio.executarCarga(f.destination,f.source,source);
        verify(f.data).commit();
        assertEquals(new java.math.BigDecimal("3.5"),f.batches.getFirst().get(5));
    }

    @Test void restauracaoDeCustosValidaCargaSemExtrairNovamente() throws Exception {
        var f=new JdbcLoadFixture();
        CarregarCustoMedio.executarCarga(f.destination,f.source,"UFX","restaurar",UUID.randomUUID().toString());
        verifyNoInteractions(f.source);
        var missing=new JdbcLoadFixture();missing.published=0;
        assertThrows(SQLException.class,()->CarregarCustoMedio.executarCarga(missing.destination,missing.source,"UFX"));
        verify(missing.data).rollback();
        assertThrows(IllegalArgumentException.class,()->CarregarCustoMedio.executarCarga(f.destination,f.source));
        assertThrows(IllegalArgumentException.class,()->CarregarCustoMedio.executarCarga(f.destination,f.source,"X"));
    }

    @ParameterizedTest @ValueSource(strings={"UFX_INTERNO","UFX_SEGREGADO","UFX_VP","S00_INTERNO","S00_SEGREGADO","S00_ARMAZENADO","IND_INTERNO"})
    void carregaTodasAsCategoriasComDadosPorLote(String category) throws Exception {
        var f=new JdbcLoadFixture();
        CarregarPosicaoEstoque.executarCarga(f.destination,f.source,category);
        verify(f.data).commit();
        assertTrue(f.batches.size()>0);
        if(category.endsWith("SEGREGADO")) assertEquals("4001",f.batches.getFirst().get(6));
        if(category.endsWith("VP")) assertEquals("3550308",f.batches.getFirst().get(7));
    }

    @Test void trataDatasAusentesInvalidasEValoresNulosSemPerderSaldo() throws Exception {
        var f=new JdbcLoadFixture();f.rows=1001;
        f.values.put("ano_validade",0);f.values.put("codigo_lote_interno",null);f.values.put("codigo_lote_fabricante"," ");
        f.values.put("codigo_local_segregado",null);
        CarregarPosicaoEstoque.executarCarga(f.destination,f.source,"UFX_SEGREGADO");
        assertNull(f.batches.getFirst().get(5));assertNull(f.batches.getFirst().get(6));
        var invalid=new JdbcLoadFixture();invalid.values.put("mes_validade",99);
        CarregarPosicaoEstoque.executarCarga(invalid.destination,invalid.source,"UFX_INTERNO");
        assertNull(invalid.batches.getFirst().get(5));
        var high=new JdbcLoadFixture();high.values.put("ano_validade",10000);
        CarregarPosicaoEstoque.executarCarga(high.destination,high.source,"IND_INTERNO");
    }

    @Test void falhasDePosicaoPreservamPublicacaoEValidamMunicipioVp() throws Exception {
        var empty=new JdbcLoadFixture();empty.rows=0;
        assertThrows(SQLException.class,()->CarregarPosicaoEstoque.executarCarga(empty.destination,empty.source,"UFX_INTERNO"));
        verify(empty.data).rollback();
        for(int ibge:List.of(0,10000000)) {
            var f=new JdbcLoadFixture();f.values.put("codigo_ibge",ibge);
            assertThrows(SQLException.class,()->CarregarPosicaoEstoque.executarCarga(f.destination,f.source,"UFX_VP"));
        }
        var missing=new JdbcLoadFixture();missing.published=0;
        assertThrows(SQLException.class,()->CarregarPosicaoEstoque.executarCarga(missing.destination,missing.source,"UFX_INTERNO","restaurar",UUID.randomUUID().toString()));
        assertThrows(IllegalArgumentException.class,()->CarregarPosicaoEstoque.executarCarga(empty.destination,empty.source));
        assertThrows(IllegalArgumentException.class,()->CarregarPosicaoEstoque.executarCarga(empty.destination,empty.source,"X"));
    }

    @Test void demandaExtraiDoisBlocosPublicaAgendaERestauraSemReconsulta() throws Exception {
        var f=new JdbcLoadFixture();f.rows=1001;
        CarregarDemandaForecast.executarCarga(f.destination,f.source);
        verify(f.data).commit();
        assertEquals(2002,f.batches.size());
        assertTrue(f.statements.stream().anyMatch(s->s.contains("INSERT INTO novo_forecast_aprovado_dia")));
        var nulls=new JdbcLoadFixture();nulls.values.put("data_aprovada",null);nulls.values.put("codigo_ibge",null);
        CarregarDemandaForecast.executarCarga(nulls.destination,nulls.source);
        assertNull(nulls.batches.getFirst().get(4));assertNull(nulls.batches.getFirst().get(9));
        var restore=new JdbcLoadFixture();
        CarregarDemandaForecast.executarCarga(restore.destination,restore.source,"restaurar",UUID.randomUUID().toString());
        verifyNoInteractions(restore.source);
        var missing=new JdbcLoadFixture();missing.published=0;
        assertThrows(SQLException.class,()->CarregarDemandaForecast.executarCarga(missing.destination,missing.source));
        assertThrows(IllegalArgumentException.class,()->CarregarDemandaForecast.executarCarga(f.destination,f.source,"X"));
    }

    @Test void tentativaMantemConexaoDeControleERejeitaTabelasArbitrarias() throws Exception {
        var f=new JdbcLoadFixture();
        DisparoCarga.definir("MANUAL",UUID.randomUUID(),UUID.randomUUID());
        try(var attempt=TentativaCarga.iniciar(f.destination,"ROTINA","UFX",null)) {
            assertThrows(IllegalArgumentException.class,()->attempt.publicar(f.data,"usuario",UUID.randomUUID()));
            attempt.falhar(new IllegalStateException("senha=privada"));
        } finally {DisparoCarga.limpar();}
        assertTrue(f.commands.stream().filter(c->c.sql().contains("mensagem_erro=?"))
            .anyMatch(c->c.parameters().containsValue("IllegalStateException")));
        var locked=new JdbcLoadFixture();locked.locked=false;
        assertThrows(SQLException.class,()->TentativaCarga.iniciar(locked.destination,"ROTINA","UFX",null));
        verify(locked.control).close();
        var sql=new JdbcLoadFixture();
        try(var attempt=TentativaCarga.iniciar(sql.destination,"ROTINA","UFX",null)) {
            attempt.falhar(new SQLException("detalhe","08001"));
        }
        assertTrue(sql.commands.stream().anyMatch(c->c.parameters().containsValue("SQLException (SQLSTATE 08001)")));
    }
}
