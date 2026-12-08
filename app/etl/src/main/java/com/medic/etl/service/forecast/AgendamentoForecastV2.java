package com.medic.etl.service.forecast;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import com.medic.etl.model.schedule.ScheduleJob;
import com.medic.etl.service.schedule.job.Job;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.List;
import java.util.concurrent.Executor;

@Slf4j
@Component
@ConditionalOnProperty(name = "etl.forecast-v2.enabled", havingValue = "true", matchIfMissing = true)
public class AgendamentoForecastV2 {
    private final DataSource destino;
    private final DataSource ufx;
    private final DataSource s00;
    private final Environment ambiente;

    public AgendamentoForecastV2(@Qualifier("pgDataSource") DataSource destino,
                                @Qualifier("UFXDataSource") DataSource ufx,
                                @Qualifier("S00DataSource") DataSource s00,
                                Environment ambiente, @Qualifier("etlExecutor") Executor executor) {
        this.destino = destino;
        this.ufx = ufx;
        this.s00 = s00;
        this.ambiente = ambiente;
    }

    public List<Job> jobs() {
        return java.util.Arrays.stream(ScheduleJob.values())
            .filter(job -> job.name().startsWith("PRODUTOS_") || job.name().startsWith("CUSTOS_")
                || job.name().startsWith("ESTOQUE_") || job.name().equals("DEMANDA_UFX"))
            .map(job -> (Job) new Job() {
                public ScheduleJob getJob() { return job; }
                public void run() {
                    var partes = job.name().split("_", 3);
                    var fonte = partes[1];
                    try {
                        switch (partes[0]) {
                            case "PRODUTOS" -> CarregarCadastroProduto.executarCarga(destino, origem(fonte), fonte);
                            case "CUSTOS" -> CarregarCustoMedio.executarCarga(destino, origem(fonte), fonte);
                            case "ESTOQUE" -> CarregarPosicaoEstoque.executarCarga(destino, origem(fonte), fonte+"_"+partes[2]);
                            case "DEMANDA" -> CarregarDemandaForecast.executarCarga(destino, origem(fonte));
                            default -> throw new IllegalArgumentException("Rotina inválida");
                        }
                    } catch (Exception e) {
                        throw new IllegalStateException("Falha na rotina " + job, e);
                    }
                }
            }).toList();
    }

    private DataSource origem(String fonte) {
        return switch (fonte) {
            case "UFX" -> ufx;
            case "S00" -> s00;
            case "IND" -> new org.springframework.jdbc.datasource.AbstractDataSource() {
                @Override
                public java.sql.Connection getConnection() throws java.sql.SQLException {
                    var url = "jdbc:mysql://%s:%s/%s?connectTimeout=10000".formatted(
                        ambiente.getRequiredProperty("MYSQL_IND_HOST"), ambiente.getRequiredProperty("MYSQL_IND_PORT"),
                        ambiente.getRequiredProperty("MYSQL_IND_DATABASE"));
                    return new DriverManagerDataSource(url, ambiente.getRequiredProperty("MYSQL_IND_USER"),
                        ambiente.getRequiredProperty("MYSQL_IND_PASSWORD")).getConnection();
                }
                @Override
                public java.sql.Connection getConnection(String usuario,String senha) throws java.sql.SQLException {
                    return getConnection();
                }
            };
            default -> throw new IllegalArgumentException("Fonte desconhecida: " + fonte);
        };
    }

}
