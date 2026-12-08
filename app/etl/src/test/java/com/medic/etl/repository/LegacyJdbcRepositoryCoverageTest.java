package com.medic.etl.repository;

import com.medic.etl.repository.catalogo.EstoqueSegregadoCatalogoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyJdbcRepositoryCoverageTest {

    @Test
    void shouldMapSegregatedParameterRepository() throws Exception {

        JdbcTemplate segregadoTemplate = mock(JdbcTemplate.class);
        ResultSet segregadoResultSet = mock(ResultSet.class);
        when(segregadoResultSet.getString("codEmpresa")).thenReturn("002");
        when(segregadoResultSet.getString("CodIBGE")).thenReturn("3550308");
        when(segregadoResultSet.getString("codSegregado")).thenReturn("10");
        stubQuery(segregadoTemplate, segregadoResultSet);
        var segregado = new EstoqueSegregadoCatalogoRepository(segregadoTemplate)
                .obterEstoqueSegregadoCatalogo().getFirst();

        assertEquals("002", segregado.getCodEmpresa());
        assertEquals("3550308", segregado.getCodIBGE());
        assertEquals("10", segregado.getCodSegregado());
    }

    @SuppressWarnings("unchecked")
    private void stubQuery(JdbcTemplate jdbcTemplate, ResultSet resultSet) {

        when(jdbcTemplate.query(anyString(), any(RowMapper.class)))
                .thenAnswer(invocation -> {
                    RowMapper<?> mapper = invocation.getArgument(1);
                    return List.of(mapper.mapRow(resultSet, 0));
                });
    }
}
