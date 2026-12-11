package com.medic.etl.repository.processamento;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ProcessamentoCustomRepositoryImpl implements ProcessamentoCustomRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProcessamentoCustomRepositoryImpl(@Qualifier("pgJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @org.springframework.transaction.annotation.Transactional
    public void excluirProcessamentosAntigos() {

        jdbcTemplate.execute("SELECT limpar_historico_cargas()");
        jdbcTemplate.update("""
                DELETE FROM agendamento_solicitacao s
                WHERE s.status IN ('CONCLUIDA','FALHOU') AND s.concluido_em < now()-interval '3 days'
                    AND NOT EXISTS (SELECT 1 FROM processamento p WHERE p.solicitacao_id=s.id)
                """);
    }
}
