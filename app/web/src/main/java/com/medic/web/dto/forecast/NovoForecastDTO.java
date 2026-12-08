package com.medic.web.dto.forecast;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public final class NovoForecastDTO {
    public static final String SEM_ANVISA = "SEM_ANVISA";
    public static final String COM_ANVISA = "COM_ANVISA";
    public static final String SEM_UNIDADE = "SEM_UNIDADE";

    private NovoForecastDTO() {}

    public record Filtros(
        @Size(max = 100) List<@Pattern(regexp = "[0-9]{7}") String> municipio,
        @Size(max = 100) List<@NotBlank @Size(max = 80) String> anvisa,
        @Size(max = 100) List<@NotBlank @Size(max = 100) String> codigoProduto
    ) {}

    public record Grupo(String codigoIbge, String municipio, String anvisa, String unidadeEstoque,
                        String anvisaChave, String unidadeChave,
                        BigDecimal estoqueTotal, BigDecimal demanda, BigDecimal necessidade) {}

    public record Empresa(String cnpj, String empresa, BigDecimal estoqueTotal,
                          BigDecimal demanda, BigDecimal necessidade) {}

    public record Produto(String codigoProduto, List<String> descricoes,
                          BigDecimal estoqueTotal, BigDecimal demanda, BigDecimal necessidade) {}

    public record BlocoConsumo(LocalDate inicio, LocalDate fim, BigDecimal quantidade) {}
    public record AprovadoDia(LocalDate data, BigDecimal quantidade) {}
    public record Carga(String fonte, String consulta, LocalDate dataReferencia, OffsetDateTime referenciaEm,
                        OffsetDateTime concluidaEm) {}
    public record Indicadores(LocalDate dataReferencia, List<BlocoConsumo> consumo,
                              BigDecimal tendenciaPorBloco, BigDecimal aprovados30Dias,
                              BigDecimal aprovados7Dias, List<AprovadoDia> agenda7Dias) {}

    public enum Ordenacao {
        MUNICIPIO("municipio"), ANVISA("anvisa"), NECESSIDADE("necessidade"),
        ESTOQUE_TOTAL("estoque_total"), DEMANDA("demanda");

        private final String coluna;

        Ordenacao(String coluna) { this.coluna = coluna; }
        public String coluna() { return coluna; }
    }

    public enum Direcao { ASC, DESC }
}
