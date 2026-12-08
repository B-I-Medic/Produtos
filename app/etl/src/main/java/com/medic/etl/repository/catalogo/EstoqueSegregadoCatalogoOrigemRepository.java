package com.medic.etl.repository.catalogo;

import com.medic.etl.dto.catalogo.EstoqueSegregadoCatalogoItemDTO;
import com.medic.etl.dto.catalogo.OrigemEstoqueSegregado;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class EstoqueSegregadoCatalogoOrigemRepository {

    private final JdbcTemplate ufxJdbcTemplate;
    private final JdbcTemplate s00JdbcTemplate;

    public EstoqueSegregadoCatalogoOrigemRepository(@Qualifier("UFXJdbcTemplate") JdbcTemplate ufxJdbcTemplate,
                                                     @Qualifier("S00JdbcTemplate") JdbcTemplate s00JdbcTemplate) {
        this.ufxJdbcTemplate = ufxJdbcTemplate;
        this.s00JdbcTemplate = s00JdbcTemplate;
    }

    public List<EstoqueSegregadoCatalogoItemDTO> consultarUfx(OrigemEstoqueSegregado empresa) {

        String codigoEmpresa = validarCodigoEmpresa(empresa.codigoEmpresa());
        String sufixoVetees = codigoEmpresa;
        String sufixoVetenc = sufixoVetencUfx(Integer.parseInt(codigoEmpresa));

        return consultar(ufxJdbcTemplate, empresa, sufixoVetees, sufixoVetenc);
    }

    public List<EstoqueSegregadoCatalogoItemDTO> consultarS00(OrigemEstoqueSegregado empresa) {

        String codigoEmpresa = validarCodigoEmpresa(empresa.codigoEmpresa());
        if (codigoEmpresa.equals("99")) {
            return s00JdbcTemplate.query("""
                    SELECT DISTINCT ESCDNC AS CODIGO
                    FROM SYSADM.VETEES99
                    WHERE ESCDNC IS NOT NULL
                    """, (rs, rowNum) -> {
                int codigo = rs.getInt("CODIGO");
                return new EstoqueSegregadoCatalogoItemDTO(empresa.id(), codigo, Integer.toString(codigo));
            });
        }
        int codigoNumerico = Integer.parseInt(codigoEmpresa);
        String sufixoVetenc = String.format("%02d", Math.floorMod(codigoNumerico - 1, 20) + 1);

        return consultar(s00JdbcTemplate, empresa, codigoEmpresa, sufixoVetenc);
    }

    private List<EstoqueSegregadoCatalogoItemDTO> consultar(JdbcTemplate jdbcTemplate,
                                                            OrigemEstoqueSegregado empresa,
                                                            String sufixoVetees,
                                                            String sufixoVetenc) {

        String sql = """
                SELECT
                    ES.ESCDNC AS CODIGO,
                    NC.NCDESC AS DESCRICAO
                FROM SYSADM.VETEES%s ES
                LEFT JOIN SYSADM.VETENC%s NC
                    ON ES.ESCDNC = NC.NCCODI
                WHERE ES.ESCDNC IS NOT NULL
                GROUP BY ES.ESCDNC, NC.NCDESC
                """.formatted(sufixoVetees, sufixoVetenc);

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            int codigo = rs.getInt("CODIGO");
            String descricao = rs.getString("DESCRICAO");
            return new EstoqueSegregadoCatalogoItemDTO(empresa.id(), codigo,
                    descricao == null || descricao.isBlank() ? Integer.toString(codigo) : descricao.trim());
        });
    }

    private String validarCodigoEmpresa(String codigoEmpresa) {

        if (codigoEmpresa == null || !codigoEmpresa.trim().matches("\\d{1,2}")) {
            throw new IllegalArgumentException("Codigo de empresa invalido para consulta de estoque segregado: " + codigoEmpresa);
        }

        return codigoEmpresa.trim();
    }

    private String sufixoVetencUfx(int codigoEmpresa) {

        return switch (codigoEmpresa) {
            case 1, 3, 4, 5, 6, 13 -> "01";
            case 7, 8 -> String.format("%02d", codigoEmpresa);
            case 11 -> "10";
            default -> throw new IllegalArgumentException(
                    "Nao ha mapeamento de VETENC para a empresa UFX " + String.format("%02d", codigoEmpresa)
            );
        };
    }
}
