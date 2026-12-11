package com.medic.web.controller.config.schedule;

import com.medic.web.support.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ScheduleExecucaoControllerTest {
    @Test void aceitaDisparoComAutorEConsultaSolicitacao() {
        var db=new ReactiveDatabaseStub();
        var controller=new ScheduleExecucaoController(db.client);
        var user=TestDataFactory.usuarioModel();
        var id=UUID.randomUUID();
        db.row(Map.of("id",id,"job","DEMANDA"));
        assertEquals(id,controller.executar(UUID.randomUUID(),user).block().get("id"));
        assertEquals(user.getId(),db.bindings.get("usuario"));
        assertEquals("DEMANDA",db.bindings.get("rotina"));
        assertEquals(id,controller.solicitacao(id).block().get("id"));
        assertEquals(1,controller.origens(id).collectList().block().size());
        assertEquals(id,db.bindings.get("id"));
        db.data.clear();
        assertThrows(ResponseStatusException.class,()->controller.executar(id,user).block());
        assertThrows(ResponseStatusException.class,()->controller.solicitacao(id).block());
        assertEquals(400,controller.erro(new ResponseStatusException(HttpStatus.BAD_REQUEST)).getStatusCode().value());
        assertEquals("mensagem",controller.erro(new ResponseStatusException(HttpStatus.CONFLICT,"mensagem")).getBody().get("message"));
    }

    @Test void historicoOrdenadoValidaLimitesETrazContagemTotal() {
        var db=new ReactiveDatabaseStub();
        var controller=new ScheduleExecucaoController(db.client);
        var id=UUID.randomUUID();
        db.row(Map.of("total",21L));
        assertEquals(2L,controller.historico(id,1,20,"inicio","DESC").block().get("quantidadePaginas"));
        assertTrue(db.statements.getFirst().contains("ORDER BY iniciado_em DESC"));
        assertEquals(21L,controller.historico(id,1,20,null,null).block().get("quantidadeRegistros"));
        assertTrue(db.sql().contains("processamento_pai_id IS NULL"));
        for(int size:List.of(0,101)) assertThrows(ResponseStatusException.class,()->controller.historico(id,1,size,null,null).block());
        assertThrows(ResponseStatusException.class,()->controller.historico(id,0,20,null,null).block());
        assertThrows(ResponseStatusException.class,()->controller.historico(id,1,20,"inicio",null).block());
        assertThrows(ResponseStatusException.class,()->controller.historico(id,1,20,null,"ASC").block());
        assertThrows(ResponseStatusException.class,()->controller.historico(id,1,20,"inicio","X").block());
        for(boolean active:List.of(true,false)) {
            db.row(Map.of("cron","0 0 7,12 * * *","ativo",active));
            var state=controller.situacao().blockFirst();
            if(active)assertNotNull(state.get("proximaExecucao"));else assertNull(state.get("proximaExecucao"));
        }
    }
}
