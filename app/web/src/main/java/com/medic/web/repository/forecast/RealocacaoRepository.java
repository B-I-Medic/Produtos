package com.medic.web.repository.forecast;

import com.medic.web.dto.forecast.RealocacaoDTO.*;
import io.r2dbc.spi.Row;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

@Repository
public class RealocacaoRepository {
    private final DatabaseClient banco;

    public RealocacaoRepository(DatabaseClient banco) {
        this.banco = banco;
    }

    public Mono<Posicao> destino(Chave chave) {
        return banco.sql("""
            SELECT * FROM vw_forecast_produto_atual
            WHERE cod_ibge = :ibge AND cnpj_titular = :cnpj AND codigo_produto = :produto
              AND anvisa = :anvisa AND unidade_estoque = :unidade AND necessidade < 0
            """).bind("ibge", chave.codigoIbge()).bind("cnpj", chave.cnpj())
            .bind("produto", chave.codigoProduto()).bind("anvisa", chave.anvisa()).bind("unidade", chave.unidade())
            .map((row, meta) -> posicao(row)).one();
    }

    public Flux<Posicao> origens(Chave destino, Produto produto, Local empresa, Local municipio,
                                 Disponibilidade disponibilidade) {
        return banco.sql("""
            SELECT * FROM vw_forecast_produto_atual
            WHERE anvisa = :anvisa AND unidade_estoque = :unidade AND estoque_total > 0
              AND (:estoque OR necessidade > 0)
              AND (codigo_produto = :produto) = :mesmoProduto
              AND (cod_ibge <> :ibge OR cnpj_titular <> :cnpj OR codigo_produto <> :produto)
              AND (:todasEmpresas OR (cnpj_titular = :cnpj) = :mesmaEmpresa)
              AND (:todosMunicipios OR (cod_ibge = :ibge) = :mesmoMunicipio)
            ORDER BY necessidade DESC, estoque_total DESC, cod_ibge, cnpj_titular, codigo_produto
            """).bind("anvisa", destino.anvisa()).bind("unidade", destino.unidade()).bind("produto", destino.codigoProduto())
            .bind("ibge", destino.codigoIbge()).bind("cnpj", destino.cnpj()).bind("mesmoProduto", produto == Produto.MESMO_CODIGO)
            .bind("estoque", disponibilidade == Disponibilidade.COM_ESTOQUE)
            .bind("todasEmpresas", empresa == Local.TODOS).bind("mesmaEmpresa", empresa == Local.MESMO)
            .bind("todosMunicipios", municipio == Local.TODOS).bind("mesmoMunicipio", municipio == Local.MESMO)
            .map((row, meta) -> posicao(row)).all();
    }

    private static Posicao posicao(Row row) {
        var chave = new Chave(row.get("cod_ibge", String.class), row.get("cnpj_titular", String.class),
            row.get("codigo_produto", String.class), row.get("anvisa", String.class), row.get("unidade_estoque", String.class));
        var descricoes = row.get("descricoes_produto", String[].class);
        return new Posicao(chave, row.get("empresa", String.class), row.get("municipio", String.class),
            descricoes == null ? List.of() : List.of(descricoes), row.get("estoque_total", BigDecimal.class),
            row.get("demanda", BigDecimal.class), row.get("necessidade", BigDecimal.class));
    }
}
