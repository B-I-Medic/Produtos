ALTER TABLE processamento
    ADD COLUMN rotina text,
    ADD COLUMN fonte text,
    ADD COLUMN categoria text,
    ADD COLUMN solicitado_por uuid REFERENCES usuario(id) ON DELETE SET NULL,
    ADD COLUMN executor_id uuid,
    ADD COLUMN atividade_em timestamptz,
    ADD COLUMN mensagem_erro text;

UPDATE processamento SET rotina = entidade WHERE rotina IS NULL;
ALTER TABLE processamento ALTER COLUMN rotina SET NOT NULL;
ALTER TABLE processamento ALTER COLUMN rotina SET DEFAULT 'ANVISA';

ALTER TABLE novo_estoque_carga ADD COLUMN processamento_id uuid REFERENCES processamento(id);
ALTER TABLE novo_estoque_custo_carga ADD COLUMN processamento_id uuid REFERENCES processamento(id);
ALTER TABLE novo_forecast_demanda_carga ADD COLUMN processamento_id uuid REFERENCES processamento(id);
ALTER TABLE novo_estoque_custo_carga ADD COLUMN concluida_em timestamptz;

ALTER TABLE anvisa_carga DROP CONSTRAINT fk_anvisa_carga_processamento;
ALTER TABLE anvisa_carga ALTER COLUMN processamento_id DROP NOT NULL;
ALTER TABLE anvisa_carga ADD CONSTRAINT fk_anvisa_carga_processamento
    FOREIGN KEY (processamento_id) REFERENCES processamento(id) ON DELETE SET NULL;

CREATE INDEX ix_processamento_rotina_inicio ON processamento(rotina, iniciado_em DESC);
CREATE INDEX ix_processamento_retencao ON processamento(concluido_em) WHERE status <> 'INICIADO';

CREATE FUNCTION limpar_historico_cargas() RETURNS void LANGUAGE plpgsql AS $$
DECLARE limite timestamptz := clock_timestamp() - interval '3 days';
BEGIN
    -- A publicação e a limpeza não podem mudar o mesmo conjunto simultaneamente.
    LOCK TABLE novo_estoque_carga, novo_estoque_custo_carga,
        novo_forecast_demanda_carga, anvisa_carga IN SHARE ROW EXCLUSIVE MODE;

    CREATE TEMP TABLE cargas_estoque_excluir ON COMMIT DROP AS
        SELECT c.id FROM novo_estoque_carga c LEFT JOIN processamento p ON p.id=c.processamento_id
        WHERE NOT c.publicada AND coalesce(p.concluido_em,c.concluida_em,c.referencia_em) < limite
          AND (p.id IS NULL OR p.status <> 'INICIADO');
    DELETE FROM novo_estoque_posicao WHERE carga_id IN (SELECT id FROM cargas_estoque_excluir);
    DELETE FROM novo_estoque_lote WHERE carga_id IN (SELECT id FROM cargas_estoque_excluir);
    DELETE FROM novo_estoque_carga WHERE id IN (SELECT id FROM cargas_estoque_excluir);

    CREATE TEMP TABLE cargas_custo_excluir ON COMMIT DROP AS
        SELECT c.id FROM novo_estoque_custo_carga c LEFT JOIN processamento p ON p.id=c.processamento_id
        WHERE NOT c.publicada AND coalesce(p.concluido_em,c.concluida_em,c.referencia_em) < limite
          AND (p.id IS NULL OR p.status <> 'INICIADO');
    DELETE FROM novo_estoque_custo_medio WHERE carga_id IN (SELECT id FROM cargas_custo_excluir);
    DELETE FROM novo_estoque_custo_carga WHERE id IN (SELECT id FROM cargas_custo_excluir);

    CREATE TEMP TABLE cargas_demanda_excluir ON COMMIT DROP AS
        SELECT c.id FROM novo_forecast_demanda_carga c LEFT JOIN processamento p ON p.id=c.processamento_id
        WHERE NOT c.publicada AND coalesce(p.concluido_em,c.concluida_em,
              c.data_referencia::timestamp AT TIME ZONE 'America/Sao_Paulo') < limite
          AND (p.id IS NULL OR p.status <> 'INICIADO');
    DELETE FROM novo_forecast_aprovado_dia WHERE carga_id IN (SELECT id FROM cargas_demanda_excluir);
    DELETE FROM novo_forecast_demanda WHERE carga_id IN (SELECT id FROM cargas_demanda_excluir);
    DELETE FROM novo_forecast_demanda_carga WHERE id IN (SELECT id FROM cargas_demanda_excluir);

    DELETE FROM anvisa_carga c USING processamento p
        WHERE p.id=c.processamento_id AND NOT c.ativa AND p.status <> 'INICIADO'
          AND p.concluido_em < limite;

    DELETE FROM processamento p WHERE p.status <> 'INICIADO' AND p.concluido_em < limite
        AND NOT EXISTS (SELECT 1 FROM novo_estoque_carga c WHERE c.processamento_id=p.id)
        AND NOT EXISTS (SELECT 1 FROM novo_estoque_custo_carga c WHERE c.processamento_id=p.id)
        AND NOT EXISTS (SELECT 1 FROM novo_forecast_demanda_carga c WHERE c.processamento_id=p.id)
        AND NOT EXISTS (SELECT 1 FROM anvisa_carga c WHERE c.processamento_id=p.id);
END $$;
