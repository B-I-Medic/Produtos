package com.medic.etl.service.forecast;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "PRODUTOS_FORECAST_TEST_DB_PASSWORD", matches = ".+")
class AgendamentoForecastV2PostgresTest {
    @Test
    void executaTodasAsCargasEPreservaCargaPublicadaQuandoOrigemFalha() throws Exception {
        var destino = new DriverManagerDataSource("jdbc:postgresql://127.0.0.1:5432/produto",
            "app-etl-dev", System.getenv("PRODUTOS_FORECAST_TEST_DB_PASSWORD"));
        var banco = new JdbcTemplate(destino);
        var ufx = dbmaker("UFX");
        var s00 = dbmaker("S00");
        var antes = banco.queryForObject("SELECT clock_timestamp()", java.time.OffsetDateTime.class);
        new AgendamentoForecastV2(destino, ufx, s00, new StandardEnvironment(), Runnable::run).jobs().forEach(com.medic.etl.service.schedule.job.Job::run);

        assertEquals(7, banco.queryForObject("""
            SELECT count(*) FROM novo_estoque_carga WHERE publicada AND concluida_em >= ?
            """, Integer.class, antes));
        assertEquals(1, banco.queryForObject("""
            SELECT count(*) FROM novo_forecast_demanda_carga WHERE publicada AND concluida_em >= ?
            """, Integer.class, antes));
        assertEquals(3, banco.queryForObject("""
            SELECT count(*) FROM novo_estoque_custo_carga WHERE publicada AND referencia_em >= ?
            """, Integer.class, antes));
        assertEquals(3, banco.queryForObject("""
            SELECT count(DISTINCT fonte) FROM novo_estoque_produto WHERE ativo AND atualizado_em >= ?
            """, Integer.class, antes));

        String publicada = "SELECT id FROM novo_forecast_demanda_carga WHERE publicada";
        var id = banco.queryForObject(publicada, UUID.class);
        var indisponivel = new DriverManagerDataSource("jdbc:postgresql://127.0.0.1:1/produto?connectTimeout=1", "invalido", "");
        assertThrows(java.sql.SQLException.class, () -> CarregarDemandaForecast.executarCarga(destino, indisponivel));
        assertEquals(id, banco.queryForObject(publicada, UUID.class));
    }

    private static DriverManagerDataSource dbmaker(String fonte) {
        return new DriverManagerDataSource(System.getenv("DBMAKER_" + fonte + "_URL"),
            System.getenv("DBMAKER_" + fonte + "_USERNAME"), System.getenv("DBMAKER_" + fonte + "_PASSWORD"));
    }
}
