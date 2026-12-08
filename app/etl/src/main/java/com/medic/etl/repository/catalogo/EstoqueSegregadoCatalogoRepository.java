package com.medic.etl.repository.catalogo;

import com.medic.etl.dto.catalogo.EstoqueSegregadoCatalogoItemDTO;
import com.medic.etl.dto.catalogo.EstoqueSegregadoCatalogoDTO;
import com.medic.etl.dto.catalogo.OrigemEstoqueSegregado;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class EstoqueSegregadoCatalogoRepository {

    private static final String UPSERT = """
            INSERT INTO estoque_segregado_catalogo (
                id, id_origem, cod_segregado, descricao
            ) VALUES (?, ?, ?, ?)
            ON CONFLICT (id_origem, cod_segregado)
            DO UPDATE SET
                descricao = EXCLUDED.descricao,
                atualizado_em = now()
            WHERE estoque_segregado_catalogo.descricao IS DISTINCT FROM EXCLUDED.descricao
            """;

    private final JdbcTemplate jdbcTemplate;

    public EstoqueSegregadoCatalogoRepository(@Qualifier("pgJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<OrigemEstoqueSegregado> listarOrigensDoSegregado() {
        return jdbcTemplate.query("""
                SELECT id, fonte, codigo_empresa
                FROM novo_estoque_empresa_origem
                WHERE fonte IN ('UFX', 'S00')
                ORDER BY fonte, codigo_empresa
                """, (rs, rowNum) -> new OrigemEstoqueSegregado(
                        rs.getObject("id", UUID.class), rs.getString("fonte"), rs.getString("codigo_empresa")));
    }

    public List<EstoqueSegregadoCatalogoDTO> obterEstoqueSegregadoCatalogo() {

        String sql = """
                select
                    es.codigo_empresa as codEmpresa,
                    es.fonte as viman,
                    es.cod_ibge as CodIBGE,
                    es.cod_segregado as codSegregado
                from novo_forecast_catalogo_segregado es
                where es.cod_ibge is not null
                order by
                    es.fonte,
                    es.codigo_empresa,
                    es.cod_ibge,
                    es.cod_segregado
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            EstoqueSegregadoCatalogoDTO dto = new EstoqueSegregadoCatalogoDTO();

            dto.setCodEmpresa(rs.getString("codEmpresa"));
            dto.setViman(rs.getString("viman"));
            dto.setCodIBGE(rs.getString("CodIBGE"));
            dto.setCodSegregado(rs.getString("codSegregado"));

            return dto;
        });
    }

    @Transactional
    public void reconciliar(Map<UUID, List<EstoqueSegregadoCatalogoItemDTO>> snapshotPorEmpresa) {

        for (Map.Entry<UUID, List<EstoqueSegregadoCatalogoItemDTO>> empresa : snapshotPorEmpresa.entrySet()) {
            List<EstoqueSegregadoCatalogoItemDTO> itens = empresa.getValue();

            if (!itens.isEmpty()) {
                jdbcTemplate.batchUpdate(UPSERT, new BatchPreparedStatementSetter() {

                    @Override
                    public void setValues(PreparedStatement ps, int index) throws SQLException {
                        EstoqueSegregadoCatalogoItemDTO item = itens.get(index);
                        ps.setObject(1, UUID.randomUUID());
                        ps.setObject(2, empresa.getKey());
                        ps.setInt(3, item.codSegregado());
                        ps.setString(4, item.descricao());
                    }

                    @Override
                    public int getBatchSize() {
                        return itens.size();
                    }
                });
            }

            excluirAusentes(empresa.getKey(), itens);
        }
    }

    private void excluirAusentes(UUID idEmpresa, List<EstoqueSegregadoCatalogoItemDTO> itens) {

        if (itens.isEmpty()) {
            jdbcTemplate.update("DELETE FROM estoque_segregado_catalogo WHERE id_origem = ? AND cod_ibge IS NULL", idEmpresa);
            return;
        }

        String placeholders = String.join(", ", java.util.Collections.nCopies(itens.size(), "?"));
        String sql = "DELETE FROM estoque_segregado_catalogo " +
                "WHERE id_origem = ? AND cod_ibge IS NULL AND cod_segregado NOT IN (" + placeholders + ")";
        List<Object> valoresSql = new ArrayList<>(itens.size() + 1);
        valoresSql.add(idEmpresa);
        itens.stream().map(EstoqueSegregadoCatalogoItemDTO::codSegregado).forEach(valoresSql::add);
        jdbcTemplate.update(sql, valoresSql.toArray());
    }
}
