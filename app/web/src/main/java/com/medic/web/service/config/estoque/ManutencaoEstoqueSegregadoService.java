package com.medic.web.service.config.estoque;

import com.medic.web.dto.config.estoque.segregado.EstoqueSegregadoCatalogoUpdateDTO;
import com.medic.web.exception.type.NotFoundException;
import com.medic.web.repository.municipio.MunicipioRepository;
import com.medic.web.repository.config.estoque.segregado.EstoqueSegregadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

@Service
public class ManutencaoEstoqueSegregadoService {

    private final MunicipioRepository municipioRepository;
    private final EstoqueSegregadoRepository repository;

    public ManutencaoEstoqueSegregadoService(MunicipioRepository municipioRepository,
                                             EstoqueSegregadoRepository repository) {
        this.municipioRepository = municipioRepository;
        this.repository = repository;
    }

    @Transactional
    public Mono<Void> update(UUID estoqueSegregadoId,
                             EstoqueSegregadoCatalogoUpdateDTO dto,
                             UUID userId) {

        return repository.findById(estoqueSegregadoId)
                .switchIfEmpty(Mono.error(new NotFoundException("local segregado", estoqueSegregadoId.toString(), "id")))
                .then(municipioRepository.findById(dto.idMunicipio()))
                .switchIfEmpty(Mono.error(new NotFoundException("município", dto.idMunicipio().toString(), "id")))
                .flatMap(municipio -> repository.vincularMunicipio(
                        estoqueSegregadoId, municipio.getCodIbge(), userId, Instant.now()))
                .flatMap(alterados -> alterados == 1 ? Mono.empty() : Mono.error(
                        new IllegalArgumentException("Local indisponível para vínculo")));
    }
}
