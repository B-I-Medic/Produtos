package com.medic.web.repository.forecast;

import com.medic.web.dto.forecast.RealocacaoDTO.*;
import com.medic.web.exception.type.NotFoundException;
import com.medic.web.model.usuario.UsuarioModel;
import io.r2dbc.spi.Row;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class RealocacaoRelatorioRepository {
    private final DatabaseClient banco;

    public RealocacaoRelatorioRepository(DatabaseClient banco) {
        this.banco = banco;
    }

    @Transactional
    public Mono<Relatorio> salvar(UsuarioModel autor, String nome, Simulacao simulacao) {
        var posicoes = reunirPosicoes(simulacao);
        return banco.sql("""
            INSERT INTO relatorio_realocacao (nome, autor_id, autor_nome)
            VALUES (:nome, :autor, :autorNome)
            RETURNING id, nome, criado_em, autor_id, autor_nome
            """).bind("nome", nome.strip()).bind("autor", autor.getId()).bind("autorNome", autor.getNome())
            .map((row, meta) -> resumo(row)).one()
            .flatMap(resumo -> inserirPosicoes(resumo.id(), posicoes)
                .flatMap(ids -> inserirLinhas(resumo.id(), simulacao.linhas(), ids)
                    .then(inserirSaldos(resumo.id(), "ORIGEM", simulacao.origens(), ids))
                    .then(inserirSaldos(resumo.id(), "DESTINO", simulacao.destinos(), ids)))
                .thenReturn(new Relatorio(resumo, simulacao)));
    }

    public Flux<Resumo> listar(UUID autor, int pagina, int tamanho) {
        return banco.sql("""
            SELECT id, nome, criado_em, autor_id, autor_nome FROM relatorio_realocacao
            WHERE autor_id = :autor ORDER BY criado_em DESC, id DESC LIMIT :limite OFFSET :deslocamento
            """).bind("autor", autor).bind("limite", tamanho).bind("deslocamento", (long) (pagina - 1) * tamanho)
            .map((row, meta) -> resumo(row)).all();
    }

    public Mono<Relatorio> abrir(UUID autor, UUID id) {
        return banco.sql("""
            SELECT id, nome, criado_em, autor_id, autor_nome
            FROM relatorio_realocacao WHERE autor_id = :autor AND id = :id
            """).bind("autor", autor).bind("id", id)
            .map((row, meta) -> resumo(row)).one()
            .switchIfEmpty(Mono.error(new NotFoundException("relatório de realocação", id.toString(), "id")))
            .flatMap(resumo -> buscarPosicoes(id).collectMap(PosicaoSalva::id, PosicaoSalva::posicao)
                .flatMap(posicoes -> buscarLinhas(id, posicoes).collectList()
                    .flatMap(linhas -> buscarSaldos(id, posicoes).collectList()
                        .map(saldos -> new Relatorio(resumo, new Simulacao(
                            linhas,
                            saldos.stream().filter(s -> s.papel().equals("ORIGEM")).map(SaldoSalvo::saldo).toList(),
                            saldos.stream().filter(s -> s.papel().equals("DESTINO")).map(SaldoSalvo::saldo).toList()
                        ))))));
    }

    public Mono<Void> excluir(UUID autor, UUID id) {
        return banco.sql("DELETE FROM relatorio_realocacao WHERE autor_id = :autor AND id = :id")
            .bind("autor", autor).bind("id", id).fetch().rowsUpdated()
            .filter(total -> total == 1)
            .switchIfEmpty(Mono.error(new NotFoundException("relatório de realocação", id.toString(), "id")))
            .then();
    }

    private Mono<Map<Chave, Long>> inserirPosicoes(UUID relatorioId, Map<Chave, Posicao> posicoes) {
        return Flux.fromIterable(posicoes.entrySet())
            .concatMap(entrada -> inserirPosicao(relatorioId, entrada.getValue())
                .map(id -> Map.entry(entrada.getKey(), id)))
            .collectMap(Map.Entry::getKey, Map.Entry::getValue, LinkedHashMap::new);
    }

    private Mono<Long> inserirPosicao(UUID relatorioId, Posicao posicao) {
        var query = banco.sql("""
            INSERT INTO relatorio_realocacao_posicao (
                relatorio_id, codigo_ibge, cnpj, codigo_produto, anvisa, unidade,
                empresa, municipio, descricoes, estoque, demanda, necessidade
            ) VALUES (
                :relatorio, :ibge, :cnpj, :produto, :anvisa, :unidade,
                :empresa, :municipio, :descricoes, :estoque, :demanda, :necessidade
            ) RETURNING id
            """).bind("relatorio", relatorioId)
            .bind("ibge", posicao.chave().codigoIbge()).bind("cnpj", posicao.chave().cnpj())
            .bind("produto", posicao.chave().codigoProduto()).bind("anvisa", posicao.chave().anvisa())
            .bind("unidade", posicao.chave().unidade()).bind("estoque", posicao.estoque())
            .bind("demanda", posicao.demanda()).bind("necessidade", posicao.necessidade());
        query = bindNullableText(query, "empresa", posicao.empresa());
        query = bindNullableText(query, "municipio", posicao.municipio());
        query = posicao.descricoes() == null
            ? query.bindNull("descricoes", String[].class)
            : query.bind("descricoes", posicao.descricoes().toArray(String[]::new));
        return query.map((row, meta) -> row.get("id", Long.class)).one();
    }

    private Mono<Void> inserirLinhas(UUID relatorioId, List<Linha> linhas, Map<Chave, Long> ids) {
        return Flux.fromIterable(linhas).index().concatMap(indexada -> {
            var linha = indexada.getT2();
            return banco.sql("""
                INSERT INTO relatorio_realocacao_linha
                    (relatorio_id, ordem, origem_posicao_id, destino_posicao_id, quantidade, disponibilidade)
                VALUES (:relatorio, :ordem, :origem, :destino, :quantidade, :disponibilidade)
                """).bind("relatorio", relatorioId).bind("ordem", Math.toIntExact(indexada.getT1() + 1))
                .bind("origem", idPosicao(ids, linha.origem())).bind("destino", idPosicao(ids, linha.destino()))
                .bind("quantidade", linha.quantidade()).bind("disponibilidade", linha.disponibilidade().name())
                .fetch().rowsUpdated().then();
        }).then();
    }

    private Mono<Void> inserirSaldos(UUID relatorioId, String papel, List<Saldo> saldos, Map<Chave, Long> ids) {
        return Flux.fromIterable(saldos).index().concatMap(indexado -> {
            var saldo = indexado.getT2();
            return banco.sql("""
                INSERT INTO relatorio_realocacao_saldo (
                    relatorio_id, posicao_id, papel, ordem,
                    quantidade_planejada, quantidade_restante, necessidade_simulada
                ) VALUES (:relatorio, :posicao, :papel, :ordem, :planejada, :restante, :necessidade)
                """).bind("relatorio", relatorioId).bind("posicao", idPosicao(ids, saldo.posicao()))
                .bind("papel", papel).bind("ordem", Math.toIntExact(indexado.getT1() + 1))
                .bind("planejada", saldo.quantidadePlanejada()).bind("restante", saldo.quantidadeRestante())
                .bind("necessidade", saldo.necessidadeSimulada())
                .fetch().rowsUpdated().then();
        }).then();
    }

    private Flux<PosicaoSalva> buscarPosicoes(UUID relatorioId) {
        return banco.sql("""
            SELECT id, codigo_ibge, cnpj, codigo_produto, anvisa, unidade,
                   empresa, municipio, descricoes, estoque, demanda, necessidade
            FROM relatorio_realocacao_posicao WHERE relatorio_id = :relatorio ORDER BY id
            """).bind("relatorio", relatorioId)
            .map((row, meta) -> new PosicaoSalva(row.get("id", Long.class), posicao(row))).all();
    }

    private Flux<Linha> buscarLinhas(UUID relatorioId, Map<Long, Posicao> posicoes) {
        return banco.sql("""
            SELECT origem_posicao_id, destino_posicao_id, quantidade, disponibilidade
            FROM relatorio_realocacao_linha WHERE relatorio_id = :relatorio ORDER BY ordem
            """).bind("relatorio", relatorioId)
            .map((row, meta) -> new Linha(
                posicaoObrigatoria(posicoes, row.get("origem_posicao_id", Long.class)),
                posicaoObrigatoria(posicoes, row.get("destino_posicao_id", Long.class)),
                row.get("quantidade", java.math.BigDecimal.class),
                Disponibilidade.valueOf(row.get("disponibilidade", String.class))
            )).all();
    }

    private Flux<SaldoSalvo> buscarSaldos(UUID relatorioId, Map<Long, Posicao> posicoes) {
        return banco.sql("""
            SELECT posicao_id, papel, quantidade_planejada, quantidade_restante, necessidade_simulada
            FROM relatorio_realocacao_saldo WHERE relatorio_id = :relatorio
            ORDER BY CASE papel WHEN 'ORIGEM' THEN 1 ELSE 2 END, ordem
            """).bind("relatorio", relatorioId)
            .map((row, meta) -> new SaldoSalvo(
                row.get("papel", String.class),
                new Saldo(
                    posicaoObrigatoria(posicoes, row.get("posicao_id", Long.class)),
                    row.get("quantidade_planejada", java.math.BigDecimal.class),
                    row.get("quantidade_restante", java.math.BigDecimal.class),
                    row.get("necessidade_simulada", java.math.BigDecimal.class)
                )
            )).all();
    }

    private static Map<Chave, Posicao> reunirPosicoes(Simulacao simulacao) {
        var posicoes = new LinkedHashMap<Chave, Posicao>();
        simulacao.linhas().forEach(linha -> {
            registrar(posicoes, linha.origem());
            registrar(posicoes, linha.destino());
        });
        simulacao.origens().forEach(saldo -> registrar(posicoes, saldo.posicao()));
        simulacao.destinos().forEach(saldo -> registrar(posicoes, saldo.posicao()));
        return posicoes;
    }

    private static void registrar(Map<Chave, Posicao> posicoes, Posicao posicao) {
        var anterior = posicoes.putIfAbsent(posicao.chave(), posicao);
        if (anterior != null && !anterior.equals(posicao)) {
            throw new IllegalArgumentException("Há dados diferentes para a mesma posição no relatório.");
        }
    }

    private static Long idPosicao(Map<Chave, Long> ids, Posicao posicao) {
        var id = ids.get(posicao.chave());
        if (id == null) throw new IllegalStateException("Posição do relatório não foi persistida.");
        return id;
    }

    private static Posicao posicaoObrigatoria(Map<Long, Posicao> posicoes, Long id) {
        var posicao = posicoes.get(id);
        if (posicao == null) throw new IllegalStateException("Posição referenciada pelo relatório não encontrada.");
        return posicao;
    }

    private static Posicao posicao(Row row) {
        var descricoes = row.get("descricoes", String[].class);
        return new Posicao(
            new Chave(row.get("codigo_ibge", String.class), row.get("cnpj", String.class),
                row.get("codigo_produto", String.class), row.get("anvisa", String.class), row.get("unidade", String.class)),
            row.get("empresa", String.class), row.get("municipio", String.class),
            descricoes == null ? null : new ArrayList<>(Arrays.asList(descricoes)),
            row.get("estoque", java.math.BigDecimal.class), row.get("demanda", java.math.BigDecimal.class),
            row.get("necessidade", java.math.BigDecimal.class)
        );
    }

    private static Resumo resumo(Row row) {
        return new Resumo(row.get("id", UUID.class), row.get("nome", String.class),
            row.get("criado_em", OffsetDateTime.class), row.get("autor_id", UUID.class), row.get("autor_nome", String.class));
    }

    private static DatabaseClient.GenericExecuteSpec bindNullableText(
        DatabaseClient.GenericExecuteSpec query, String parametro, String valor
    ) {
        return valor == null ? query.bindNull(parametro, String.class) : query.bind(parametro, valor);
    }

    private record PosicaoSalva(Long id, Posicao posicao) {}
    private record SaldoSalvo(String papel, Saldo saldo) {}
}
