package com.medic.etl.service.forecast;

import com.medic.etl.model.schedule.ScheduleJob;
import com.medic.etl.service.schedule.job.Job;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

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

    private record Rotina(ScheduleJob job, List<String> fontes, String categoria) {}

    public List<Job> jobs() {
        return List.of(
            new Rotina(ScheduleJob.PRODUTOS, List.of("UFX", "S00", "IND"), null),
            new Rotina(ScheduleJob.CUSTOS, List.of("UFX", "S00", "IND"), null),
            new Rotina(ScheduleJob.ESTOQUE_INTERNO, List.of("UFX", "S00", "IND"), "INTERNO"),
            new Rotina(ScheduleJob.ESTOQUE_SEGREGADO, List.of("UFX", "S00"), "SEGREGADO"),
            new Rotina(ScheduleJob.ESTOQUE_VP, List.of("UFX"), "VP"),
            new Rotina(ScheduleJob.ESTOQUE_ARMAZENADO, List.of("S00"), "ARMAZENADO"),
            new Rotina(ScheduleJob.DEMANDA, List.of("UFX"), null)
        ).stream().map(rotina -> (Job) new Job() {
            @Override
            public ScheduleJob getJob() { return rotina.job(); }

            @Override
            public void run() { executarGrupo(rotina); }
        }).toList();
    }

    private void executarGrupo(Rotina rotina) {
        var contexto = DisparoCarga.atual();
        try (var tentativa = TentativaCarga.iniciar(destino, rotina.job().name(), null, rotina.categoria())) {
            DisparoCarga.definir(contexto == null ? "MANUAL" : contexto.tipo(),
                contexto == null ? null : contexto.usuario(),
                contexto == null ? null : contexto.solicitacao(), tentativa.id());
            try {
                var falhas = new ArrayList<Exception>();
                for (var fonte : rotina.fontes()) {
                    try {
                        executarOrigem(rotina, fonte);
                    } catch (Exception falha) {
                        falhas.add(falha);
                    }
                }
                if (!falhas.isEmpty()) {
                    var erro = new IllegalStateException("Uma ou mais origens falharam na rotina " + rotina.job());
                    falhas.forEach(erro::addSuppressed);
                    throw erro;
                }
                try (var conexao = destino.getConnection()) {
                    conexao.setAutoCommit(false);
                    tentativa.publicar(conexao, null, null);
                    conexao.commit();
                    tentativa.confirmar();
                }
            } catch (Exception falha) {
                tentativa.falhar(falha);
                throw falha;
            } finally {
                if (contexto == null) DisparoCarga.limpar();
                else DisparoCarga.definir(contexto.tipo(), contexto.usuario(), contexto.solicitacao(),
                    contexto.processamentoPai());
            }
        } catch (Exception falha) {
            throw new IllegalStateException("Falha na rotina " + rotina.job(), falha);
        }
    }

    private void executarOrigem(Rotina rotina, String fonte) throws Exception {
        switch (rotina.job()) {
            case PRODUTOS -> CarregarCadastroProduto.executarCarga(destino, origem(fonte), fonte);
            case CUSTOS -> CarregarCustoMedio.executarCarga(destino, origem(fonte), fonte);
            case DEMANDA -> CarregarDemandaForecast.executarCarga(destino, origem(fonte));
            default -> CarregarPosicaoEstoque.executarCarga(destino, origem(fonte), fonte + "_" + rotina.categoria());
        }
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
                public java.sql.Connection getConnection(String usuario, String senha) throws java.sql.SQLException {
                    return getConnection();
                }
            };
            default -> throw new IllegalArgumentException("Fonte desconhecida: " + fonte);
        };
    }
}
