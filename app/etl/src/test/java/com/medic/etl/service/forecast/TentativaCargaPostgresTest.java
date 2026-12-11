package com.medic.etl.service.forecast;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import java.sql.Connection;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named="PRODUTOS_ATTEMPT_TEST_PASSWORD",matches=".+")
class TentativaCargaPostgresTest {
    private final DriverManagerDataSource destino = new DriverManagerDataSource(
        System.getenv().getOrDefault("PRODUTOS_TEST_DB_URL","jdbc:postgresql://127.0.0.1:5432/produto"),"app-etl-dev",System.getenv("PRODUTOS_ATTEMPT_TEST_PASSWORD"));
    private final JdbcTemplate banco=new JdbcTemplate(destino);

    @Test
    void registraFalhaMesmoComRollbackDaCarga() {
        var antes=banco.queryForObject("SELECT id FROM carga_demanda WHERE publicada",UUID.class);
        var falha=new DriverManagerDataSource("jdbc:postgresql://127.0.0.1:1/produto?connectTimeout=1","x","");
        assertThrows(Exception.class,()->CarregarDemandaForecast.executarCarga(destino,falha));
        assertEquals(antes,banco.queryForObject("SELECT id FROM carga_demanda WHERE publicada",UUID.class));
        assertEquals("FALHOU",banco.queryForObject("""
            SELECT status FROM processamento WHERE rotina='DEMANDA_UFX' ORDER BY iniciado_em DESC LIMIT 1
            """,String.class));
    }

    @Test
    void impedeConcorrenciaEConfirmaSucessoNaMesmaTransacao() throws Exception {
        var rotina="TESTE_"+UUID.randomUUID();
        try {
            try (var tentativa=TentativaCarga.iniciar(destino,rotina,"UFX",null)) {
                assertThrows(Exception.class,()->TentativaCarga.iniciar(destino,rotina,"UFX",null));
                try (var c=destino.getConnection()) {
                    c.setAutoCommit(false);
                    tentativa.publicar(c,null,null);
                    c.commit();
                    tentativa.confirmar();
                }
            }
            assertEquals("CONCLUIDO",banco.queryForObject("SELECT status FROM processamento WHERE rotina=?",String.class,rotina));
        } finally { banco.update("DELETE FROM processamento WHERE rotina=?",rotina); }
    }

    @Test
    void retencaoRemoveConjuntoAntigoEPreservaCargaPublicada() throws Exception {
        try (var c=destino.getConnection()) {
            c.setAutoCommit(false);
            try {
                var processoAntigo=UUID.randomUUID();
                var processoAtivo=UUID.randomUUID();
                var cargaAntiga=UUID.randomUUID();
                var paiAtivo=UUID.randomUUID();
                var paiAntigo=UUID.randomUUID();
                executar(c,"""
                    INSERT INTO processamento(id,iniciado_em,concluido_em,status,entidade,tipo_disparo,rotina)
                    VALUES (?,now()-interval '6 days',now()-interval '5 days','CONCLUIDO','CARGA','MANUAL','TESTE_RETENCAO')
                    """,processoAntigo);
                executar(c,"""
                    INSERT INTO processamento(id,iniciado_em,concluido_em,status,entidade,tipo_disparo,rotina)
                    VALUES (?,now()-interval '6 days',now()-interval '5 days','CONCLUIDO','CARGA','MANUAL','TESTE_ATIVO')
                    """,processoAtivo);
                for(var pai:java.util.List.of(paiAtivo,paiAntigo)) {
                    executar(c,"""
                        INSERT INTO processamento(id,iniciado_em,concluido_em,status,entidade,tipo_disparo,rotina)
                        VALUES (?,now()-interval '6 days',now()-interval '5 days','CONCLUIDO','CARGA','MANUAL','TESTE_GERAL')
                        """,pai);
                }
                executar(c,"UPDATE processamento SET processamento_pai_id=? WHERE id=?",paiAtivo,processoAtivo);
                executar(c,"UPDATE processamento SET processamento_pai_id=? WHERE id=?",paiAntigo,processoAntigo);
                executar(c,"""
                    UPDATE carga_estoque SET processamento_id=?,referencia_em=now()-interval '5 days',
                        concluida_em=now()-interval '5 days' WHERE publicada AND fonte='UFX' AND categoria='INTERNO'
                    """,processoAtivo);
                executar(c,"""
                    INSERT INTO carga_estoque(id,fonte,categoria,referencia_em,concluida_em,processamento_id)
                    VALUES (?,'UFX','INTERNO',now()-interval '5 days',now()-interval '5 days',?)
                    """,cargaAntiga,processoAntigo);
                executar(c,"""
                    INSERT INTO lote_estoque(carga_id,fonte,codigo_empresa,codigo_produto,codigo_interno)
                    VALUES (?,'UFX','01','TESTE_RETENCAO','TESTE')
                    """,cargaAntiga);
                executar(c,"""
                    INSERT INTO posicao_estoque(carga_id,fonte,codigo_empresa,codigo_produto,lote_id,quantidade)
                    SELECT carga_id,fonte,codigo_empresa,codigo_produto,id,1
                    FROM lote_estoque WHERE carga_id=?
                    """,cargaAntiga);
                var custo=UUID.randomUUID();
                var demanda=UUID.randomUUID();
                var anvisa=UUID.randomUUID();
                executar(c,"""
                    INSERT INTO carga_custo_medio(id,fonte,referencia_em,processamento_id)
                    VALUES (?,'UFX',now()-interval '5 days',?)
                    """,custo,processoAntigo);
                executar(c,"""
                    INSERT INTO custo_medio_produto(carga_id,fonte,codigo_empresa,codigo_produto,custo_unitario)
                    VALUES (?,'UFX','01','TESTE',1)
                    """,custo);
                executar(c,"""
                    INSERT INTO carga_demanda(id,data_referencia,processamento_id)
                    VALUES (?,current_date-5,?)
                    """,demanda,processoAntigo);
                executar(c,"""
                    INSERT INTO demanda_produto(carga_id,fonte,codigo_empresa,codigo_produto,cod_ibge,
                        consumo_bloco_1,consumo_bloco_2,consumo_bloco_3,quantidade_orcamentos_aprovados)
                    VALUES (?,'UFX','01','TESTE','3550308',1,1,1,1)
                    """,demanda);
                executar(c,"""
                    INSERT INTO demanda_aprovada_dia(carga_id,codigo_empresa,codigo_produto,cod_ibge,data_prevista,quantidade)
                    VALUES (?,'01','TESTE','3550308',current_date,1)
                    """,demanda);
                executar(c,"""
                    INSERT INTO anvisa_carga(id,processamento_id,criado_em,ativa)
                    VALUES (?,?,now()-interval '5 days',false)
                    """,anvisa,processoAntigo);
                executar(c,"INSERT INTO anvisa_produto(carga_id,numero_registro_cadastro) VALUES (?,'TESTE')",anvisa);
                executar(c,"""
                    INSERT INTO anvisa_modelo(carga_id,numero_registro_cadastro,modelo_ordem,ds_modelo_produto_medico)
                    VALUES (?,'TESTE',1,'TESTE')
                    """,anvisa);
                executar(c,"UPDATE carga_custo_medio SET processamento_id=? WHERE publicada",processoAtivo);
                executar(c,"UPDATE carga_demanda SET processamento_id=? WHERE publicada",processoAtivo);
                executar(c,"UPDATE anvisa_carga SET processamento_id=? WHERE ativa",processoAtivo);
                executar(c,"SELECT limpar_historico_cargas()");
                assertEquals(0,total(c,"SELECT count(*) FROM carga_custo_medio WHERE id=?",custo));
                assertEquals(0,total(c,"SELECT count(*) FROM custo_medio_produto WHERE carga_id=?",custo));
                assertEquals(0,total(c,"SELECT count(*) FROM carga_demanda WHERE id=?",demanda));
                assertEquals(0,total(c,"SELECT count(*) FROM demanda_produto WHERE carga_id=?",demanda));
                assertEquals(0,total(c,"SELECT count(*) FROM demanda_aprovada_dia WHERE carga_id=?",demanda));
                assertEquals(0,total(c,"SELECT count(*) FROM anvisa_carga WHERE id=?",anvisa));
                assertEquals(0,total(c,"SELECT count(*) FROM anvisa_produto WHERE carga_id=?",anvisa));
                assertEquals(0,total(c,"SELECT count(*) FROM anvisa_modelo WHERE carga_id=?",anvisa));
                assertEquals(0,total(c,"SELECT count(*) FROM carga_estoque WHERE id=?",cargaAntiga));
                assertEquals(0,total(c,"SELECT count(*) FROM posicao_estoque WHERE carga_id=?",cargaAntiga));
                assertEquals(0,total(c,"SELECT count(*) FROM lote_estoque WHERE carga_id=?",cargaAntiga));
                assertEquals(0,total(c,"SELECT count(*) FROM processamento WHERE id=?",processoAntigo));
                assertEquals(0,total(c,"SELECT count(*) FROM processamento WHERE id=?",paiAntigo));
                assertEquals(1,total(c,"SELECT count(*) FROM processamento WHERE id=?",paiAtivo));
                assertEquals(1,total(c,"SELECT count(*) FROM processamento WHERE id=?",processoAtivo));
                assertEquals(1,total(c,"SELECT count(*) FROM carga_estoque WHERE processamento_id=? AND publicada",processoAtivo));
            } finally { c.rollback(); }
        }
    }

    @Test
    void executaSolicitacaoManualUmaVezERegistraFalha() {
        var schedule=banco.queryForObject("SELECT id FROM agendamento_rotina WHERE job='DEMANDA'",UUID.class);
        var pedido=UUID.randomUUID();
        banco.update("INSERT INTO agendamento_solicitacao(id,agendamento_id) VALUES (?,?)",pedido,schedule);
        try {
            var indisponivel=new DriverManagerDataSource("jdbc:postgresql://127.0.0.1:1/produto?connectTimeout=1","x","");
            var cargas=new AgendamentoForecastV2(destino,indisponivel,indisponivel,
                    new org.springframework.core.env.StandardEnvironment(),Runnable::run);
            var configuracao=org.mockito.Mockito.mock(com.medic.etl.config.schedule.DynamicSchedulingConfig.class);
            org.mockito.Mockito.when(configuracao.todasRotinas()).thenReturn(cargas.jobs());
            @SuppressWarnings("unchecked")
            var provider=(org.springframework.beans.factory.ObjectProvider<com.medic.etl.config.schedule.DynamicSchedulingConfig>)
                    org.mockito.Mockito.mock(org.springframework.beans.factory.ObjectProvider.class);
            org.mockito.Mockito.when(provider.getObject()).thenReturn(configuracao);
            var executor=new com.medic.etl.config.schedule.ExecucaoRotinaService(destino,banco,Runnable::run,provider);
            executor.consumirSolicitacoes();
            executor.consumirSolicitacoes();
            assertEquals("FALHOU",banco.queryForObject("SELECT status FROM agendamento_solicitacao WHERE id=?",String.class,pedido));
            assertEquals(1,banco.queryForObject("SELECT count(*) FROM processamento WHERE solicitacao_id=?",Integer.class,pedido));
            assertEquals("MANUAL",banco.queryForObject("SELECT tipo_disparo FROM processamento WHERE solicitacao_id=?",String.class,pedido));
        } finally {
            banco.update("DELETE FROM processamento WHERE processamento_pai_id IN (SELECT id FROM processamento WHERE solicitacao_id=?)",pedido);
            banco.update("DELETE FROM processamento WHERE solicitacao_id=?",pedido);
            banco.update("DELETE FROM agendamento_solicitacao WHERE id=?",pedido);
        }
    }

    @Test
    void recuperaInterrompidosSomenteQuandoTravaFoiLiberada() throws Exception {
        var rotina="TESTE_RECUPERACAO_"+UUID.randomUUID();
        @SuppressWarnings("unchecked")
        var provider=(org.springframework.beans.factory.ObjectProvider<com.medic.etl.config.schedule.DynamicSchedulingConfig>)
                org.mockito.Mockito.mock(org.springframework.beans.factory.ObjectProvider.class);
        var executor=new com.medic.etl.config.schedule.ExecucaoRotinaService(destino,banco,Runnable::run,provider);
        try {
            try(var tentativa=TentativaCarga.iniciar(destino,rotina,"UFX",null)) {
                banco.update("UPDATE processamento SET atividade_em=now()-interval '5 minutes' WHERE rotina=?",rotina);
                executor.recuperarInterrompidos();
                assertEquals("INICIADO",banco.queryForObject("SELECT status FROM processamento WHERE rotina=?",String.class,rotina));
            }
            banco.update("UPDATE processamento SET status='INICIADO',concluido_em=null,atividade_em=now()-interval '5 minutes' WHERE rotina=?",rotina);
            executor.recuperarInterrompidos();
            assertEquals("INTERROMPIDO",banco.queryForObject("SELECT status FROM processamento WHERE rotina=?",String.class,rotina));
        } finally { banco.update("DELETE FROM processamento WHERE rotina=?",rotina); }
    }

    private static void executar(Connection c,String sql,Object...valores) throws Exception {
        try(var s=c.prepareStatement(sql)) {
            for(int i=0;i<valores.length;i++)s.setObject(i+1,valores[i]);
            s.execute();
        }
    }
    private static int total(Connection c,String sql,Object parametro) throws Exception {
        try(var s=c.prepareStatement(sql)) {
            s.setObject(1,parametro);
            try(var r=s.executeQuery()){r.next();return r.getInt(1);}
        }
    }
}
