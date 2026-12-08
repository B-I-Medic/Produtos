package com.medic.web.repository.config.estoque.segregado;

import com.medic.web.model.config.estoque.EstoqueSegregadoCatalogoModel;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import reactor.core.publisher.Mono;

import java.time.Instant;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface EstoqueSegregadoRepository extends
        ReactiveCrudRepository<EstoqueSegregadoCatalogoModel, UUID>,
        EstoqueSegregadoRepositoryCustom
{
    @Modifying
    @Query("""
            UPDATE estoque_segregado_catalogo c
            SET cod_ibge = :codIbge, atualizado_por = :usuario, atualizado_em = :agora
            WHERE c.id = :id
              AND EXISTS (SELECT 1 FROM novo_forecast_catalogo_segregado v WHERE v.id = c.id)
            """)
    Mono<Integer> vincularMunicipio(UUID id, String codIbge, UUID usuario, Instant agora);
}
