package com.medic.web.service.forecast;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.medic.web.dto.forecast.RealocacaoDTO.*;
import com.medic.web.repository.forecast.RealocacaoRepository;
import com.medic.web.service.auth.JwtService;
import com.medic.web.exception.type.NotFoundException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class RealocacaoService {
    private final RealocacaoRepository repositorio;
    private final JwtService jwt;
    private final ObjectMapper json;

    public RealocacaoService(RealocacaoRepository repositorio, JwtService jwt, ObjectMapper json) {
        this.repositorio = repositorio;
        this.jwt = jwt;
        this.json = json;
    }

    public Mono<Busca> buscar(UUID autor, Chave chave, Produto produto, Local empresa, Local municipio,
                              Disponibilidade disponibilidade) {
        if (chave.anvisa().equals("SEM_ANVISA") || chave.unidade().equals("SEM_UNIDADE")) {
            return Mono.error(invalido("Realocação exige Anvisa e unidade preenchidas."));
        }
        return repositorio.destino(chave)
            .switchIfEmpty(Mono.error(new NotFoundException("posição de destino com falta", chave.codigoProduto(), "produto")))
            .flatMap(destino -> {
                var falta = limiteDestino(destino);
                return repositorio.origens(chave, produto, empresa, municipio, disponibilidade)
                    .map(origem -> new Linha(origem, destino, BigDecimal.ZERO, disponibilidade))
                    .filter(linha -> limiteOrigem(linha).signum() > 0)
                    .map(linha -> new Origem(linha.origem(), limiteOrigem(linha),
                        jwt.assinarPosicaoRealocacao(autor.toString(), json.writeValueAsString(linha))))
                    .collectList().map(origens -> new Busca(destino, falta, origens));
            });
    }

    public Simulacao simular(UUID autor, List<Item> itens) {
        var linhas = new ArrayList<Linha>();
        var posicoes = new LinkedHashMap<Chave, Posicao>();
        var saidas = new LinkedHashMap<Chave, BigDecimal>();
        var entradas = new LinkedHashMap<Chave, BigDecimal>();
        var limitesOrigem = new LinkedHashMap<Chave, BigDecimal>();
        for (int indice = 0; indice < itens.size(); indice++) {
            var item = itens.get(indice);
            var dados = ler(autor, item.token());
            var origem = dados.origem().chave();
            var destino = dados.destino().chave();
            registrar(posicoes, dados.origem());
            registrar(posicoes, dados.destino());
            var quantidade = item.quantidade();
            if (quantidade.signum() <= 0 || (inteira(origem) && quantidade.stripTrailingZeros().scale() > 0)) {
                throw invalido("Quantidade inválida na linha " + (indice + 1) + ".");
            }
            var retirada = saidas.merge(origem, quantidade, BigDecimal::add);
            var recebida = entradas.merge(destino, quantidade, BigDecimal::add);
            if (retirada.compareTo(limiteOrigem(dados)) > 0 || recebida.compareTo(limiteDestino(dados.destino())) > 0) {
                throw invalido("Quantidade acima do limite da origem ou do destino na linha " + (indice + 1) + ".");
            }
            limitesOrigem.put(origem, limiteOrigem(dados));
            linhas.add(new Linha(dados.origem(), dados.destino(), quantidade, dados.disponibilidade()));
        }
        var origens = saidas.entrySet().stream().map(e -> saldo(posicoes.get(e.getKey()), e.getValue(),
            limitesOrigem.get(e.getKey()), saidas, entradas)).toList();
        var destinos = entradas.entrySet().stream().map(e -> saldo(posicoes.get(e.getKey()), e.getValue(),
            limiteDestino(posicoes.get(e.getKey())), saidas, entradas)).toList();
        return new Simulacao(linhas, origens, destinos);
    }

    private Linha ler(UUID autor, String token) {
        try {
            return json.readValue(jwt.lerPosicaoRealocacao(autor.toString(), token), Linha.class);
        } catch (JWTVerificationException | tools.jackson.core.JacksonException falha) {
            throw invalido("A origem selecionada não pertence a esta simulação.");
        }
    }

    private static void registrar(Map<Chave, Posicao> posicoes, Posicao posicao) {
        var anterior = posicoes.putIfAbsent(posicao.chave(), posicao);
        if (anterior != null && !anterior.equals(posicao)) {
            throw invalido("Há saldos diferentes para a mesma posição. Use a mesma referência na montagem.");
        }
    }

    private static Saldo saldo(Posicao posicao, BigDecimal planejada, BigDecimal limite,
                                Map<Chave, BigDecimal> saidas, Map<Chave, BigDecimal> entradas) {
        var necessidade = posicao.necessidade().add(entradas.getOrDefault(posicao.chave(), BigDecimal.ZERO))
            .subtract(saidas.getOrDefault(posicao.chave(), BigDecimal.ZERO));
        return new Saldo(posicao, planejada, limite.subtract(planejada), necessidade);
    }

    private static BigDecimal limiteOrigem(Linha linha) {
        var origem = linha.origem();
        var limite = linha.disponibilidade() == Disponibilidade.COM_ESTOQUE ? origem.estoque()
            : origem.estoque().min(origem.necessidade());
        return inteira(origem.chave()) ? limite.setScale(0, RoundingMode.FLOOR) : limite;
    }

    private static BigDecimal limiteDestino(Posicao destino) {
        var falta = destino.necessidade().negate();
        return inteira(destino.chave()) ? falta.setScale(0, RoundingMode.CEILING) : falta;
    }

    private static boolean inteira(Chave chave) {
        return chave.unidade().equalsIgnoreCase("UN");
    }

    private static IllegalArgumentException invalido(String mensagem) {
        return new IllegalArgumentException(mensagem);
    }
}
