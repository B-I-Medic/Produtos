package com.medic.web.repository.config.estoque.segregado;

import com.medic.web.dto.config.estoque.segregado.EstoqueSegregadoEmpresaDTO;
import com.medic.web.dto.config.estoque.segregado.EstoqueSegregadoPaginaDTO;
import com.medic.web.dto.config.estoque.segregado.EstoqueSegregadoResponseDTO;
import com.medic.web.dto.municipio.MunicipioResponseDTO;
import com.medic.web.model.empresa.Viman;
import io.r2dbc.spi.Row;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Repository
public class EstoqueSegregadoRepositoryCustomImpl implements EstoqueSegregadoRepositoryCustom {

    private static final String FROM_SQL = """
            FROM novo_forecast_catalogo_segregado esp
            JOIN novo_estoque_empresa_origem origem
              ON origem.fonte = esp.fonte AND origem.codigo_empresa = esp.codigo_empresa
            JOIN novo_estoque_empresa e ON e.cnpj = origem.cnpj_titular
            LEFT JOIN municipio m ON m.cod_ibge = esp.cod_ibge
            LEFT JOIN (
                SELECT DISTINCT fonte, codigo_empresa, codigo_local_segregado
                FROM (
                    SELECT fonte, codigo_empresa, codigo_local_segregado
                    FROM novo_estoque_detalhe_atual
                    WHERE categoria = 'SEGREGADO' AND NOT vencido
                      AND btrim(codigo_tipo) ~ '^[1]([.]0+)?$'
                    GROUP BY fonte, codigo_empresa, codigo_local_segregado, codigo_produto
                    HAVING SUM(quantidade) > 0
                ) saldos_por_produto
            ) saldo ON saldo.fonte = esp.fonte AND saldo.codigo_empresa = esp.codigo_empresa
                AND saldo.codigo_local_segregado = esp.cod_segregado::text
            """;

    private static final String FIND_PAGE_SQL = """
            SELECT esp.id AS id,
                   esp.cod_segregado AS cod_segregado,
                   esp.descricao AS descricao,
                   esp.ativo AS ativo,
                   saldo.fonte IS NOT NULL AS tem_saldo_elegivel,
                   esp.id_empresa AS empresa_id,
                   e.descricao AS empresa_descricao,
                   esp.fonte AS empresa_viman,
                   esp.codigo_empresa AS empresa_codigo_empresa,
                   m.id AS municipio_id,
                   m.descricao AS municipio_descricao,
                   m.cod_ibge AS municipio_codigo_ibge,
                   m.estado AS municipio_estado
            """ + FROM_SQL;

    private static final String COUNT_SQL = "SELECT COUNT(*) AS total " + FROM_SQL;

    private static final Map<String, String> ORDER_BY_COLUMNS = Map.of(
            "empresa", "LOWER(e.descricao)",
            "descricao", "LOWER(esp.descricao)",
            "municipio", "LOWER(m.descricao)",
            "situacao", "(m.id IS NOT NULL)"
    );

    private final DatabaseClient databaseClient;

    public EstoqueSegregadoRepositoryCustomImpl(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    @Override
    public Flux<EstoqueSegregadoEmpresaDTO> listarEmpresasDoCatalogo() {
        return databaseClient.sql("""
                SELECT s.id, e.descricao
                FROM novo_estoque_empresa_origem s
                JOIN novo_estoque_empresa e ON e.cnpj = s.cnpj_titular
                WHERE EXISTS (SELECT 1 FROM estoque_segregado_catalogo c WHERE c.id_origem = s.id)
                ORDER BY lower(e.descricao), s.id
                """)
                .map((row, metadata) -> new EstoqueSegregadoEmpresaDTO(
                        row.get("id", UUID.class), row.get("descricao", String.class)))
                .all();
    }

    @Override
    @Transactional
    public Flux<EstoqueSegregadoResponseDTO> findPageByEmpresaAndFilter(UUID idEmpresa,
                                                                         EstoqueSegregadoPaginaDTO filtro,
                                                                         long limite,
                                                                         long deslocamento) {
        String sql = FIND_PAGE_SQL + where(idEmpresa, filtro) + orderBy(filtro)
                + " LIMIT :limite OFFSET :deslocamento";

        var query = bindFilters(databaseClient.sql(sql), idEmpresa, filtro)
                .bind("limite", limite)
                .bind("deslocamento", deslocamento);

        return query.map((row, metadata) -> mapResponse(row)).all();
    }

    @Override
    public Mono<Long> countByEmpresaAndFilter(UUID idEmpresa, EstoqueSegregadoPaginaDTO filtro) {

        return bindFilters(databaseClient.sql(COUNT_SQL + where(idEmpresa, filtro)), idEmpresa, filtro)
                .map((row, metadata) -> Objects.requireNonNull(row.get("total", Long.class)))
                .one();
    }

    private EstoqueSegregadoResponseDTO mapResponse(Row row) {

        var empresa = new EstoqueSegregadoResponseDTO.Empresa(
                row.get("empresa_id", UUID.class),
                row.get("empresa_descricao", String.class),
                Viman.valueOf(row.get("empresa_viman", String.class)),
                row.get("empresa_codigo_empresa", String.class)
        );

        UUID municipioId = row.get("municipio_id", UUID.class);
        MunicipioResponseDTO municipio = municipioId == null ? null : new MunicipioResponseDTO(
                municipioId,
                row.get("municipio_descricao", String.class),
                row.get("municipio_codigo_ibge", String.class),
                row.get("municipio_estado", String.class)
        );

        return new EstoqueSegregadoResponseDTO(
                row.get("id", UUID.class),
                row.get("cod_segregado", Integer.class),
                row.get("descricao", String.class),
                Boolean.TRUE.equals(row.get("ativo", Boolean.class)),
                empresa,
                municipio,
                Boolean.TRUE.equals(row.get("tem_saldo_elegivel", Boolean.class)),
                municipio == null ? EstoqueSegregadoResponseDTO.Situacao.SEM_MUNICIPIO
                        : EstoqueSegregadoResponseDTO.Situacao.VINCULADO
        );
    }

    private DatabaseClient.GenericExecuteSpec bindFilters(DatabaseClient.GenericExecuteSpec query,
                                                          UUID idEmpresa,
                                                          EstoqueSegregadoPaginaDTO filtro) {

        if (idEmpresa != null) query = query.bind("idEmpresa", idEmpresa);

        if (filtro == null) return query;

        if (filtro.getDescricao() != null) query = query.bind("descricao", filtro.getDescricao());
        if (filtro.getMunicipio() != null) query = query.bind("municipio", filtro.getMunicipio());

        return query;
    }

    private String where(UUID idEmpresa, EstoqueSegregadoPaginaDTO filtro) {
        List<String> conditions = new ArrayList<>();

        if (idEmpresa != null) conditions.add("esp.id_empresa = :idEmpresa");
        if (filtro != null && filtro.getVisao() == EstoqueSegregadoPaginaDTO.Visao.PENDENCIAS) {
            conditions.add("m.id IS NULL");
            conditions.add("saldo.fonte IS NOT NULL");
        }

        if (filtro != null && filtro.getDescricao() != null) {
            conditions.add("LOWER(TRIM(esp.descricao)) = LOWER(TRIM(:descricao))");
        }
        if (filtro != null && filtro.getMunicipio() != null) conditions.add("m.id = :municipio");

        return conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
    }

    private String orderBy(EstoqueSegregadoPaginaDTO filtro) {

        if (filtro == null || (filtro.getOrdenarPor() == null && filtro.getDirecaoOrdenacao() == null)) {
            return "";
        }
        if (filtro.getOrdenarPor() == null || filtro.getDirecaoOrdenacao() == null) {
            throw new IllegalArgumentException("Informe a coluna e a direção da ordenação");
        }
        String field = filtro.getOrdenarPor().toLowerCase(Locale.ROOT);

        String column = ORDER_BY_COLUMNS.get(field);

        if (column == null) throw new IllegalArgumentException("Campo inválido para ordenação de estoques segregados");

        String direction = filtro.getDirecaoOrdenacao().toUpperCase(Locale.ROOT);

        if (!"ASC".equals(direction) && !"DESC".equals(direction)) {
            throw new IllegalArgumentException("A direção da ordenação deve ser ASC ou DESC");
        }

        return " ORDER BY " + column + " " + direction + ", esp.id ASC";
    }
}
