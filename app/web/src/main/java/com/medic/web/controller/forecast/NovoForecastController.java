package com.medic.web.controller.forecast;

import com.medic.web.dto.forecast.NovoForecastDTO.*;
import com.medic.web.dto.pagina.PaginaResponseDTO;
import com.medic.web.repository.forecast.NovoForecastRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/forecast/v2")
public class NovoForecastController {
    private final NovoForecastRepository repository;

    public NovoForecastController(NovoForecastRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/municipios-anvisa")
    public Mono<PaginaResponseDTO<Grupo>> listarGrupos(
        @Valid @ModelAttribute Filtros filtros,
        @RequestParam(defaultValue = "1") @Min(1) int numeroPagina,
        @RequestParam(defaultValue = "20") @Min(1) @Max(200) int tamanhoPagina,
        @RequestParam(defaultValue = "MUNICIPIO") Ordenacao ordenarPor,
        @RequestParam(defaultValue = "ASC") Direcao direcaoOrdenacao
    ) {
        return repository.listarGrupos(filtros, numeroPagina, tamanhoPagina, ordenarPor, direcaoOrdenacao);
    }

    @GetMapping("/empresas")
    public Mono<List<Empresa>> listarEmpresas(
        @Valid @ModelAttribute Filtros filtros,
        @RequestParam @Pattern(regexp = "[0-9]{7}") String codigoIbge,
        @RequestParam @NotBlank @Size(max = 80) String anvisaGrupo,
        @RequestParam @NotBlank @Size(max = 30) String unidadeGrupo
    ) {
        return repository.listarEmpresas(filtros, codigoIbge, anvisaGrupo, unidadeGrupo).collectList();
    }

    @GetMapping("/produtos")
    public Mono<List<Produto>> listarProdutos(
        @Valid @ModelAttribute Filtros filtros,
        @RequestParam @Pattern(regexp = "[0-9]{7}") String codigoIbge,
        @RequestParam @NotBlank @Size(max = 80) String anvisaGrupo,
        @RequestParam @NotBlank @Size(max = 30) String unidadeGrupo,
        @RequestParam @Pattern(regexp = "[0-9]{14}") String cnpjEmpresa
    ) {
        return repository.listarProdutos(filtros, codigoIbge, anvisaGrupo, unidadeGrupo, cnpjEmpresa).collectList();
    }

    @GetMapping("/cargas")
    public Mono<List<Carga>> cargas() {
        return repository.cargas().collectList();
    }

    @GetMapping("/produtos/indicadores")
    public Mono<Indicadores> indicadores(
        @RequestParam @Pattern(regexp = "[0-9]{7}") String codigoIbge,
        @RequestParam @NotBlank @Size(max = 80) String anvisaGrupo,
        @RequestParam @NotBlank @Size(max = 30) String unidadeGrupo,
        @RequestParam @Pattern(regexp = "[0-9]{14}") String cnpjEmpresa,
        @RequestParam @NotBlank @Size(max = 100) String codigoProduto
    ) {
        return repository.indicadores(codigoIbge, anvisaGrupo, unidadeGrupo, cnpjEmpresa, codigoProduto);
    }
}
