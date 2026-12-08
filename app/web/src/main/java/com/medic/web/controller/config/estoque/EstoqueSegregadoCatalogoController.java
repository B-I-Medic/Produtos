package com.medic.web.controller.config.estoque;

import com.medic.web.dto.config.estoque.segregado.EstoqueSegregadoEmpresaDTO;
import com.medic.web.dto.config.estoque.segregado.EstoqueSegregadoCatalogoUpdateDTO;
import com.medic.web.dto.config.estoque.segregado.EstoqueSegregadoPaginaDTO;
import com.medic.web.dto.config.estoque.segregado.EstoqueSegregadoResponseDTO;
import com.medic.web.dto.pagina.PaginaResponseDTO;
import com.medic.web.model.usuario.UsuarioModel;
import com.medic.web.service.config.estoque.ConsultaEstoqueSegregadoService;
import com.medic.web.service.config.estoque.ManutencaoEstoqueSegregadoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/estoque/segregado")
public class EstoqueSegregadoCatalogoController {

    private final ManutencaoEstoqueSegregadoService service;

    private final ConsultaEstoqueSegregadoService consultaService;

    public EstoqueSegregadoCatalogoController(ManutencaoEstoqueSegregadoService service,
                                             ConsultaEstoqueSegregadoService consultaService) {
        this.service = service;
        this.consultaService = consultaService;
    }

    @GetMapping("/empresas")
    public Mono<List<EstoqueSegregadoEmpresaDTO>> listarEmpresasDoCatalogo() {
        return consultaService.listarEmpresasDoCatalogo();
    }

    @GetMapping("/get/paginado")
    public Mono<PaginaResponseDTO<EstoqueSegregadoResponseDTO>> getPage(
            @ModelAttribute @Valid EstoqueSegregadoPaginaDTO filtro) {
        if (filtro.getVisao() == null) filtro.setVisao(EstoqueSegregadoPaginaDTO.Visao.TODOS);
        return consultaService.getPage(filtro.getEmpresa(), filtro);
    }

    @PutMapping("/{estoqueSegregadoId}/municipio")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> update(@RequestBody @Valid Mono<EstoqueSegregadoCatalogoUpdateDTO> dto,
                             @PathVariable @NotNull(message = "O ID do estoque segregado e obrigatorio") UUID estoqueSegregadoId,
                             @AuthenticationPrincipal UsuarioModel user) {

        return dto.flatMap(estoqueSegregado ->
                service.update(estoqueSegregadoId, estoqueSegregado, user.getId()));
    }

}
