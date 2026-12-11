package com.medic.web.repository.forecast;

import com.medic.web.dto.forecast.RealocacaoDTO.*;
import com.medic.web.controller.forecast.RealocacaoController;
import com.medic.web.service.forecast.RealocacaoService;
import com.medic.web.service.auth.JwtService;
import com.medic.web.support.*;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.*;
import tools.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RealocacaoFlowTest {
    private final ObjectMapper json=new ObjectMapper();
    private final JwtService jwt=new JwtService();
    private final UUID author=UUID.randomUUID();
    private Chave key(String product,String unit) {return new Chave("3550308","12345678000199",product,"123",unit);}
    private Posicao position(String product,String unit,String stock,String need) {
        return new Posicao(key(product,unit),"Empresa","Cidade",List.of("Produto"),new BigDecimal(stock),
            BigDecimal.TEN,new BigDecimal(need));
    }
    private String token(Posicao source,Posicao target,Disponibilidade mode) {
        return jwt.assinarPosicaoRealocacao(author.toString(),json.writeValueAsString(new Linha(source,target,BigDecimal.ZERO,mode)));
    }

    @Test void acumulaRetiradasEEntradasSemMovimentarEstoque() {
        var repository=mock(RealocacaoRepository.class);
        var service=new RealocacaoService(repository,jwt,json);
        var source=position("P1","UN","10","5");
        var target=position("P2","UN","0","-2.2");
        var t=token(source,target,Disponibilidade.COM_ESTOQUE);
        var simulation=service.simular(author,List.of(new Item(t,BigDecimal.ONE),new Item(t,new BigDecimal("2"))));
        assertEquals(new BigDecimal("7"),simulation.origens().getFirst().quantidadeRestante());
        assertEquals(new BigDecimal("0.8"),simulation.destinos().getFirst().necessidadeSimulada());
        verifyNoInteractions(repository);
        assertThrows(IllegalArgumentException.class,()->service.simular(author,List.of(new Item(t,new BigDecimal("4")))));
        assertThrows(IllegalArgumentException.class,()->service.simular(author,List.of(new Item(t,new BigDecimal("0.5")))));
        assertThrows(IllegalArgumentException.class,()->service.simular(author,List.of(new Item(t,BigDecimal.ZERO))));
        assertThrows(IllegalArgumentException.class,()->service.simular(UUID.randomUUID(),List.of(new Item(t,BigDecimal.ONE))));
        var invalid=jwt.assinarPosicaoRealocacao(author.toString(),"{");
        assertThrows(IllegalArgumentException.class,()->service.simular(author,List.of(new Item(invalid,BigDecimal.ONE))));
        var changed=token(position("P1","UN","20","5"),target,Disponibilidade.COM_ESTOQUE);
        assertThrows(IllegalArgumentException.class,()->service.simular(author,List.of(new Item(t,BigDecimal.ONE),new Item(changed,BigDecimal.ONE))));
        var lowSource=position("P3","UN","1","1");
        assertThrows(IllegalArgumentException.class,()->service.simular(author,List.of(new Item(token(lowSource,target,Disponibilidade.COM_ESTOQUE),new BigDecimal("2")))));
        var decimalSource=position("P1","ML","10","2.5");
        var decimalTarget=position("P2","ML","0","-2.5");
        assertEquals(new BigDecimal("2.0"),service.simular(author,List.of(new Item(
            token(decimalSource,decimalTarget,Disponibilidade.SOMENTE_COM_SOBRA),new BigDecimal("0.5"))))
            .origens().getFirst().quantidadeRestante());
    }

    @Test void buscaCalculaLimitesConformeUnidadeDisponibilidadeEIdentidade() {
        var repository=mock(RealocacaoRepository.class);
        var service=new RealocacaoService(repository,jwt,json);
        var source=position("P1","UN","10.8","2.8");
        var target=position("P2","UN","0","-2.2");
        when(repository.destino(target.chave())).thenReturn(Mono.just(target));
        when(repository.origens(target.chave(),Produto.MESMO_CODIGO,Local.TODOS,Local.TODOS,Disponibilidade.SOMENTE_COM_SOBRA))
            .thenReturn(Flux.just(source,position("P3","UN","2","-1")));
        var result=service.buscar(author,target.chave(),Produto.MESMO_CODIGO,Local.TODOS,Local.TODOS,Disponibilidade.SOMENTE_COM_SOBRA).block();
        assertEquals(new BigDecimal("3"),result.quantidadeMaximaDestino());
        assertEquals(1,result.origens().size());
        assertEquals(new BigDecimal("2"),result.origens().getFirst().quantidadeMaxima());
        assertNotNull(jwt.lerPosicaoRealocacao(author.toString(),result.origens().getFirst().token()));
        assertThrows(IllegalArgumentException.class,()->service.buscar(author,
            new Chave("3550308","12345678000199","P","SEM_ANVISA","UN"),Produto.MESMO_CODIGO,Local.TODOS,Local.TODOS,Disponibilidade.COM_ESTOQUE).block());
        assertThrows(IllegalArgumentException.class,()->service.buscar(author,
            new Chave("3550308","12345678000199","P","123","SEM_UNIDADE"),Produto.MESMO_CODIGO,Local.TODOS,Local.TODOS,Disponibilidade.COM_ESTOQUE).block());
        when(repository.destino(target.chave())).thenReturn(Mono.empty());
        assertThrows(com.medic.web.exception.type.NotFoundException.class,()->service.buscar(author,target.chave(),Produto.MESMO_CODIGO,Local.TODOS,Local.TODOS,Disponibilidade.COM_ESTOQUE).block());
    }

    private Map<String,Object> row() {
        return new HashMap<>(Map.of("cod_ibge","3550308","cnpj_titular","12345678000199","codigo_produto","P1",
            "anvisa","123","unidade_estoque","UN","empresa","Empresa","municipio","Cidade",
            "estoque_total",BigDecimal.TEN,"demanda",BigDecimal.ONE,"necessidade",new BigDecimal("9")));
    }

    @Test void consultasPreservamChaveEFiltrosDeOrigens() {
        var db=new ReactiveDatabaseStub();db.row(row());
        var repository=new RealocacaoRepository(db.client);
        assertEquals("P1",repository.destino(key("P1","UN")).block().chave().codigoProduto());
        assertTrue(db.sql().contains("necessidade < 0"));
        for(var product:Produto.values()) for(var local:Local.values()) for(var mode:Disponibilidade.values()) {
            assertEquals(1,repository.origens(key("P1","UN"),product,local,local,mode).collectList().block().size());
            assertEquals(mode==Disponibilidade.COM_ESTOQUE,db.bindings.get("estoque"));
            assertEquals(local==Local.TODOS,db.bindings.get("todasEmpresas"));
        }
        var values=row();values.put("descricoes_produto",new String[]{"Descrição"});db.row(values);
        assertEquals(List.of("Descrição"),repository.destino(key("P1","UN")).block().descricoes());
    }

    private Map<String,Object> savedPositionRow(long id, Posicao position) {
        var key=position.chave();
        var row=new HashMap<String,Object>();
        row.put("id",id);
        row.put("codigo_ibge",key.codigoIbge());
        row.put("cnpj",key.cnpj());
        row.put("codigo_produto",key.codigoProduto());
        row.put("anvisa",key.anvisa());
        row.put("unidade",key.unidade());
        row.put("empresa",position.empresa());
        row.put("municipio",position.municipio());
        row.put("descricoes",position.descricoes()==null?null:position.descricoes().toArray(String[]::new));
        row.put("estoque",position.estoque());
        row.put("demanda",position.demanda());
        row.put("necessidade",position.necessidade());
        return row;
    }

    @Test void abrirRemontaLinhasEPosicoesDoModeloRelacional() {
        var db=new ReactiveDatabaseStub();
        var user=TestDataFactory.usuarioModel();
        var id=UUID.randomUUID();
        var source=position("P1","UN","10","5");
        var target=position("P2","UN","0","-2");
        db.row(new HashMap<>(Map.of("id",id,"nome","Relatório","criado_em",OffsetDateTime.now(),
            "autor_id",user.getId(),"autor_nome",user.getNome())));
        db.rowsForStatement("FROM relatorio_realocacao_posicao",List.of(
            savedPositionRow(11,source),savedPositionRow(22,target)));
        db.rowsForStatement("FROM relatorio_realocacao_linha",List.of(Map.of(
            "origem_posicao_id",11L,"destino_posicao_id",22L,"quantidade",new BigDecimal("2"),
            "disponibilidade",Disponibilidade.COM_ESTOQUE.name())));
        db.rowsForStatement("FROM relatorio_realocacao_saldo",List.of(
            Map.of("posicao_id",11L,"papel","ORIGEM","quantidade_planejada",new BigDecimal("2"),
                "quantidade_restante",new BigDecimal("8"),"necessidade_simulada",new BigDecimal("5")),
            Map.of("posicao_id",22L,"papel","DESTINO","quantidade_planejada",new BigDecimal("2"),
                "quantidade_restante",new BigDecimal("2"),"necessidade_simulada",BigDecimal.ZERO)));

        var report=new RealocacaoRelatorioRepository(db.client).abrir(user.getId(),id).block();

        assertNotNull(report);
        assertEquals(id,report.resumo().id());
        assertEquals(1,report.simulacao().linhas().size());
        assertEquals(source,report.simulacao().linhas().getFirst().origem());
        assertEquals(target,report.simulacao().linhas().getFirst().destino());
        assertEquals(new BigDecimal("2"),report.simulacao().linhas().getFirst().quantidade());
        assertEquals(new BigDecimal("8"),report.simulacao().origens().getFirst().quantidadeRestante());
        assertEquals(BigDecimal.ZERO,report.simulacao().destinos().getFirst().necessidadeSimulada());
    }

    @Test void relatoriosESuasRotasSempreUsamOAutorAutenticado() {
        var db=new ReactiveDatabaseStub();
        var user=TestDataFactory.usuarioModel();
        var id=UUID.randomUUID();
        var simulation=new Simulacao(List.of(),List.of(),List.of());
        db.rowsForStatement("FROM relatorio_realocacao_posicao", List.of());
        db.rowsForStatement("FROM relatorio_realocacao_linha", List.of());
        db.rowsForStatement("FROM relatorio_realocacao_saldo", List.of());
        var values=new HashMap<String,Object>(Map.of("id",id,"nome","Relatório","criado_em",OffsetDateTime.now(),
            "autor_id",user.getId(),"autor_nome",user.getNome(),"simulacao",json.writeValueAsString(simulation)));
        db.row(values);
        var repository=new RealocacaoRelatorioRepository(db.client);
        assertEquals(id,repository.salvar(user,"  Relatório  ",simulation).block().resumo().id());
        assertEquals("Relatório",db.bindings.get("nome"));
        assertEquals(user.getId(),db.bindings.get("autor"));
        var service=mock(RealocacaoService.class);
        when(service.simular(user.getId(),List.of())).thenReturn(simulation);
        when(service.buscar(user.getId(),key("P1","UN"),Produto.MESMO_CODIGO,Local.TODOS,Local.TODOS,Disponibilidade.COM_ESTOQUE))
            .thenReturn(Mono.just(new Busca(position("P1","UN","0","-1"),BigDecimal.ONE,List.of())));
        var controller=new RealocacaoController(service,repository);
        assertEquals(1,controller.listar(user,1,20).block().size());
        assertEquals(id,controller.abrir(user,id).block().resumo().id());
        assertNotNull(controller.salvar(user,new Salvar("Relatório",List.of())).block());
        assertNotNull(controller.simular(user,new Simular(List.of())));
        assertNotNull(controller.buscar(user,key("P1","UN"),Produto.MESMO_CODIGO,Local.TODOS,Local.TODOS,Disponibilidade.COM_ESTOQUE).block());
        controller.excluir(user,id).block();
        db.updated=0;
        assertThrows(com.medic.web.exception.type.NotFoundException.class,()->repository.excluir(user.getId(),id).block());
        db.data.clear();
        assertThrows(com.medic.web.exception.type.NotFoundException.class,()->repository.abrir(user.getId(),id).block());
    }
}
