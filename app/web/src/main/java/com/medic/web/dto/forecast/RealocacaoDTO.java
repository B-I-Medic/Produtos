package com.medic.web.dto.forecast;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class RealocacaoDTO {
    private RealocacaoDTO() {}

    public enum Produto { MESMO_CODIGO, OUTRO_CODIGO }
    public enum Local { TODOS, MESMO, OUTROS }
    public enum Disponibilidade { COM_ESTOQUE, SOMENTE_COM_SOBRA }

    public record Chave(
        @NotBlank @Pattern(regexp = "[0-9]{7}") String codigoIbge,
        @NotBlank @Pattern(regexp = "[0-9]{14}") String cnpj,
        @NotBlank @Size(max = 100) String codigoProduto,
        @NotBlank @Size(max = 80) String anvisa,
        @NotBlank @Size(max = 30) String unidade
    ) {}

    public record Posicao(Chave chave, String empresa, String municipio, List<String> descricoes,
                          BigDecimal estoque, BigDecimal demanda, BigDecimal necessidade) {}
    public record Origem(Posicao posicao, BigDecimal quantidadeMaxima, String token) {}
    public record Busca(Posicao destino, BigDecimal quantidadeMaximaDestino, List<Origem> origens) {}

    public record Item(@NotBlank @Size(max = 12000) String token,
                       @NotNull @DecimalMin(value = "0", inclusive = false) @Digits(integer = 15, fraction = 6)
                       BigDecimal quantidade) {}
    public record Simular(@NotEmpty @Size(max = 100) List<@NotNull @Valid Item> itens) {}
    public record Salvar(@NotBlank @Size(max = 150) String nome,
                         @NotEmpty @Size(max = 100) List<@NotNull @Valid Item> itens) {}
    public record Linha(Posicao origem, Posicao destino, BigDecimal quantidade, Disponibilidade disponibilidade) {}
    public record Saldo(Posicao posicao, BigDecimal quantidadePlanejada, BigDecimal quantidadeRestante,
                        BigDecimal necessidadeSimulada) {}
    public record Simulacao(List<Linha> linhas, List<Saldo> origens, List<Saldo> destinos) {}
    public record Resumo(UUID id, String nome, OffsetDateTime criadoEm, UUID autorId, String autorNome) {}
    public record Relatorio(Resumo resumo, Simulacao simulacao) {}
}
