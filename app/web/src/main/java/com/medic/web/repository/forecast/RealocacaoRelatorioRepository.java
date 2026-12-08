package com.medic.web.repository.forecast;

import com.medic.web.dto.forecast.RealocacaoDTO.*;
import com.medic.web.exception.type.NotFoundException;
import com.medic.web.model.usuario.UsuarioModel;
import io.r2dbc.spi.Row;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;
import java.util.UUID;

@Repository
public class RealocacaoRelatorioRepository {
    private final DatabaseClient banco;
    private final ObjectMapper json;

    public RealocacaoRelatorioRepository(DatabaseClient banco, ObjectMapper json) {
        this.banco = banco;
        this.json = json;
    }

    public Mono<Relatorio> salvar(UsuarioModel autor, String nome, Simulacao simulacao) {
        return banco.sql("""
            INSERT INTO novo_forecast_realocacao (nome, autor_id, autor_nome, simulacao)
            VALUES (:nome, :autor, :autorNome, CAST(:simulacao AS jsonb))
            RETURNING id, nome, criado_em, autor_id, autor_nome
            """).bind("nome", nome.strip()).bind("autor", autor.getId()).bind("autorNome", autor.getNome())
            .bind("simulacao", json.writeValueAsString(simulacao))
            .map((row, meta) -> new Relatorio(resumo(row), simulacao)).one();
    }

    public Flux<Resumo> listar(UUID autor, int pagina, int tamanho) {
        return banco.sql("""
            SELECT id, nome, criado_em, autor_id, autor_nome FROM novo_forecast_realocacao
            WHERE autor_id = :autor ORDER BY criado_em DESC, id DESC LIMIT :limite OFFSET :deslocamento
            """).bind("autor", autor).bind("limite", tamanho).bind("deslocamento", (long) (pagina - 1) * tamanho)
            .map((row, meta) -> resumo(row)).all();
    }

    public Mono<Relatorio> abrir(UUID autor, UUID id) {
        return banco.sql("""
            SELECT id, nome, criado_em, autor_id, autor_nome, simulacao::text AS simulacao
            FROM novo_forecast_realocacao WHERE autor_id = :autor AND id = :id
            """).bind("autor", autor).bind("id", id)
            .map((row, meta) -> new Relatorio(resumo(row), json.readValue(row.get("simulacao", String.class), Simulacao.class)))
            .one().switchIfEmpty(Mono.error(new NotFoundException("relatório de realocação", id.toString(), "id")));
    }

    public Mono<Void> excluir(UUID autor, UUID id) {
        return banco.sql("DELETE FROM novo_forecast_realocacao WHERE autor_id = :autor AND id = :id")
            .bind("autor", autor).bind("id", id).fetch().rowsUpdated()
            .filter(total -> total == 1)
            .switchIfEmpty(Mono.error(new NotFoundException("relatório de realocação", id.toString(), "id")))
            .then();
    }

    private static Resumo resumo(Row row) {
        return new Resumo(row.get("id", UUID.class), row.get("nome", String.class),
            row.get("criado_em", OffsetDateTime.class), row.get("autor_id", UUID.class), row.get("autor_nome", String.class));
    }
}
