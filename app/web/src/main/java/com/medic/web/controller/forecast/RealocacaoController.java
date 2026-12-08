package com.medic.web.controller.forecast;

import com.medic.web.dto.forecast.RealocacaoDTO.*;
import com.medic.web.model.usuario.UsuarioModel;
import com.medic.web.repository.forecast.RealocacaoRelatorioRepository;
import com.medic.web.service.forecast.RealocacaoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/forecast/v2/realocacoes")
public class RealocacaoController {
    private final RealocacaoService service;
    private final RealocacaoRelatorioRepository relatorios;

    public RealocacaoController(RealocacaoService service, RealocacaoRelatorioRepository relatorios) {
        this.service = service;
        this.relatorios = relatorios;
    }

    @GetMapping("/origens")
    public Mono<Busca> buscar(@AuthenticationPrincipal UsuarioModel usuario, @Valid @ModelAttribute Chave destino,
        @RequestParam(defaultValue = "MESMO_CODIGO") Produto produto,
        @RequestParam(defaultValue = "TODOS") Local empresaOrigem,
        @RequestParam(defaultValue = "TODOS") Local municipioOrigem,
        @RequestParam(defaultValue = "COM_ESTOQUE") Disponibilidade disponibilidade) {
        return service.buscar(usuario.getId(), destino, produto, empresaOrigem, municipioOrigem,
            disponibilidade);
    }

    @PostMapping("/simulacao")
    public Simulacao simular(@AuthenticationPrincipal UsuarioModel usuario, @Valid @RequestBody Simular requisicao) {
        return service.simular(usuario.getId(), requisicao.itens());
    }

    @PostMapping("/relatorios")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Relatorio> salvar(@AuthenticationPrincipal UsuarioModel usuario, @Valid @RequestBody Salvar requisicao) {
        return relatorios.salvar(usuario, requisicao.nome(), service.simular(usuario.getId(), requisicao.itens()));
    }

    @GetMapping("/relatorios")
    public Mono<List<Resumo>> listar(@AuthenticationPrincipal UsuarioModel usuario,
        @RequestParam(defaultValue = "1") @Min(1) int numeroPagina,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamanhoPagina) {
        return relatorios.listar(usuario.getId(), numeroPagina, tamanhoPagina).collectList();
    }

    @GetMapping("/relatorios/{id}")
    public Mono<Relatorio> abrir(@AuthenticationPrincipal UsuarioModel usuario, @PathVariable UUID id) {
        return relatorios.abrir(usuario.getId(), id);
    }

    @DeleteMapping("/relatorios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> excluir(@AuthenticationPrincipal UsuarioModel usuario, @PathVariable UUID id) {
        return relatorios.excluir(usuario.getId(), id);
    }
}
