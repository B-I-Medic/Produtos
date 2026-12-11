package com.medic.web.controller.config.schedule;

import com.medic.web.model.usuario.UsuarioModel;
import org.springframework.http.HttpStatus;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/schedule")
public class ScheduleExecucaoController {
    private final DatabaseClient banco;
    public ScheduleExecucaoController(DatabaseClient banco) { this.banco=banco; }

    @ExceptionHandler(ResponseStatusException.class)
    public org.springframework.http.ResponseEntity<Map<String,String>> erro(ResponseStatusException erro) {
        return org.springframework.http.ResponseEntity.status(erro.getStatusCode())
            .body(Map.of("message",erro.getReason()==null ? "Requisição inválida" : erro.getReason()));
    }

    @PostMapping("/{id}/executar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Mono<Map<String,Object>> executar(@PathVariable UUID id,@AuthenticationPrincipal UsuarioModel usuario) {
        return banco.sql("""
            SELECT job FROM agendamento_rotina WHERE id=:id
            """).bind("id",id).map((r,m)->r.get("job",String.class)).one()
            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,"Rotina não encontrada")))
            .flatMap(rotina->banco.sql("""
                INSERT INTO agendamento_solicitacao(agendamento_id,solicitado_por)
                SELECT :id,:usuario WHERE NOT EXISTS (
                    SELECT 1 FROM processamento WHERE rotina=:rotina AND status='INICIADO')
                ON CONFLICT DO NOTHING RETURNING id
                """).bind("id",id).bind("usuario",usuario.getId()).bind("rotina",rotina)
                .map((r,m)->r.get("id",UUID.class)).one()
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,"Rotina em execução ou já solicitada"))))
            .map(solicitacao->Map.<String,Object>of("id",solicitacao,"status","PENDENTE"));
    }

    @GetMapping("/{id}/processamentos")
    public Mono<Map<String,Object>> historico(@PathVariable UUID id,
            @RequestParam(defaultValue="1") int numeroPagina,
            @RequestParam(defaultValue="20") int tamanhoPagina,
            @RequestParam(required=false) String ordenarPor,
            @RequestParam(required=false) String direcaoOrdenacao) {
        if (numeroPagina<1 || tamanhoPagina<1 || tamanhoPagina>100) {
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,"Paginação inválida"));
        }
        String ordem="";
        if (ordenarPor!=null || direcaoOrdenacao!=null) {
            String coluna=Map.of("inicio","iniciado_em","fim","concluido_em","status","status").get(ordenarPor == null ? "" : ordenarPor);
            if (coluna==null || (direcaoOrdenacao == null || !List.of("ASC","DESC").contains(direcaoOrdenacao))) {
                return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,"Ordenação inválida"));
            }
            ordem=" ORDER BY "+coluna+" "+direcaoOrdenacao+", p.id";
        }
        var base=" FROM processamento p JOIN agendamento_rotina s ON s.job=p.rotina WHERE s.id=:id AND p.processamento_pai_id IS NULL";
        var linhas=banco.sql("""
            SELECT p.id,p.rotina,p.fonte,p.categoria,p.status,p.tipo_disparo,p.solicitado_por,
                p.iniciado_em,p.concluido_em,p.atividade_em,p.mensagem_erro,p.processamento_pai_id
            """+base+ordem+" LIMIT :limite OFFSET :offset")
            .bind("id",id).bind("limite",tamanhoPagina).bind("offset",(long)(numeroPagina-1)*tamanhoPagina)
            .fetch().all().collectList();
        return Mono.zip(linhas,banco.sql("SELECT count(*) AS total"+base).bind("id",id)
            .map((r,m)->r.get("total",Long.class)).one())
            .map(r->Map.<String,Object>of("pagina",r.getT1(),"quantidadeRegistros",r.getT2(),
                "quantidadePaginas",(r.getT2()+tamanhoPagina-1)/tamanhoPagina));
    }

    @GetMapping("/execucoes")
    public reactor.core.publisher.Flux<Map<String,Object>> situacao() {
        return banco.sql("""
            SELECT s.id,s.job,s.cron,s.ativo,p.id AS processamento_id,p.status,p.iniciado_em,
                p.concluido_em,p.mensagem_erro,
                extract(epoch FROM coalesce(p.concluido_em,clock_timestamp())-p.iniciado_em) AS duracao_segundos,
                (SELECT max(concluido_em) FROM processamento h WHERE h.rotina=s.job AND h.processamento_pai_id IS NULL
                    AND h.status='CONCLUIDO') AS ultimo_sucesso_em
            FROM agendamento_rotina s LEFT JOIN LATERAL (
                SELECT * FROM processamento h WHERE h.rotina=s.job AND h.processamento_pai_id IS NULL
                ORDER BY h.iniciado_em DESC,h.id DESC LIMIT 1
            ) p ON true
            """).fetch().all().map(row -> {
                var resultado=new java.util.LinkedHashMap<String,Object>(row);
                var agora=java.time.ZonedDateTime.now(java.time.ZoneId.of("America/Sao_Paulo"));
                var proxima=org.springframework.scheduling.support.CronExpression.parse((String)row.get("cron")).next(agora);
                resultado.put("proximaExecucao",Boolean.TRUE.equals(row.get("ativo")) ? proxima : null);
                return resultado;
            });
    }

    @GetMapping("/processamentos/{id}/origens")
    public reactor.core.publisher.Flux<Map<String,Object>> origens(@PathVariable UUID id) {
        return banco.sql("""
            SELECT id,rotina,fonte,categoria,status,iniciado_em,concluido_em,mensagem_erro
            FROM processamento WHERE processamento_pai_id=:id
            """).bind("id",id).fetch().all();
    }

    @GetMapping("/solicitacoes/{id}")
    public Mono<Map<String,Object>> solicitacao(@PathVariable UUID id) {
        return banco.sql("SELECT id,agendamento_id AS schedule_id,status,solicitado_em,concluido_em,mensagem FROM agendamento_solicitacao WHERE id=:id")
            .bind("id",id).fetch().one()
            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,"Solicitação não encontrada")));
    }
}
