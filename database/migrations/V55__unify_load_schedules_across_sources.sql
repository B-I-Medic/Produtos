LOCK TABLE config_schedule IN SHARE ROW EXCLUSIVE MODE;

INSERT INTO config_schedule(id,job,cron,ativo,atualizado_em)
VALUES (gen_random_uuid(),'EXCLUIR_PROCESSAMENTOS_ANTIGOS','0 0 7 * * MON-FRI',true,now())
ON CONFLICT (job) DO NOTHING;

CREATE TEMP TABLE mapa_rotinas (antiga text PRIMARY KEY, nova text NOT NULL, prioridade integer NOT NULL) ON COMMIT DROP;
INSERT INTO mapa_rotinas VALUES
('PRODUTOS_UFX','PRODUTOS',0),
('PRODUTOS_S00','PRODUTOS',1),
('PRODUTOS_IND','PRODUTOS',2),
('CUSTOS_UFX','CUSTOS',0),
('CUSTOS_S00','CUSTOS',1),
('CUSTOS_IND','CUSTOS',2),
('ESTOQUE_UFX_INTERNO','ESTOQUE_INTERNO',0),
('ESTOQUE_S00_INTERNO','ESTOQUE_INTERNO',1),
('ESTOQUE_IND_INTERNO','ESTOQUE_INTERNO',2),
('ESTOQUE_UFX_SEGREGADO','ESTOQUE_SEGREGADO',0),
('ESTOQUE_S00_SEGREGADO','ESTOQUE_SEGREGADO',1),
('ESTOQUE_UFX_VP','ESTOQUE_VP',0),
('ESTOQUE_S00_ARMAZENADO','ESTOQUE_ARMAZENADO',0),
('DEMANDA_UFX','DEMANDA',0);

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM processamento p JOIN mapa_rotinas m ON m.antiga=p.rotina WHERE p.status='INICIADO') THEN
        RAISE EXCEPTION 'Conclua as cargas em execução antes de unificar os agendamentos';
    END IF;
END $$;

CREATE TEMP TABLE rotinas_destino ON COMMIT DROP AS
SELECT DISTINCT ON (m.nova) m.nova, coalesce(s.id,gen_random_uuid()) AS id,
       coalesce(s.cron,'0 0 7,12 * * *') AS cron, coalesce(s.ativo,true) AS ativo,
       s.atualizado_por,s.atualizado_em,s.ultima_execucao
FROM mapa_rotinas m LEFT JOIN config_schedule s ON s.job=m.antiga
ORDER BY m.nova,(s.id IS NULL),m.prioridade;

CREATE TEMP TABLE ids_agendamentos ON COMMIT DROP AS
SELECT s.id AS antigo_id,d.id AS novo_id
FROM config_schedule s JOIN mapa_rotinas m ON m.antiga=s.job
JOIN rotinas_destino d ON d.nova=m.nova;

-- Mantém uma solicitação pendente por rotina unificada.
WITH pedidos AS (
    SELECT q.id,row_number() OVER (
        PARTITION BY m.novo_id
        ORDER BY (q.status='EM_EXECUCAO') DESC,q.solicitado_em,q.id
    ) AS ordem
    FROM schedule_solicitacao q JOIN ids_agendamentos m ON m.antigo_id=q.schedule_id
    WHERE q.status IN ('PENDENTE','EM_EXECUCAO')
)
UPDATE schedule_solicitacao q
SET status='FALHOU',concluido_em=clock_timestamp(),mensagem='Solicitação consolidada após unificação das rotinas'
FROM pedidos p WHERE p.id=q.id AND p.ordem>1;

UPDATE config_schedule s SET job=d.nova FROM rotinas_destino d WHERE s.id=d.id;

INSERT INTO config_schedule(id,job,cron,ativo,atualizado_por,atualizado_em,ultima_execucao)
SELECT d.id,d.nova,d.cron,d.ativo,d.atualizado_por,coalesce(d.atualizado_em,now()),d.ultima_execucao
FROM rotinas_destino d WHERE NOT EXISTS (SELECT 1 FROM config_schedule s WHERE s.id=d.id);

UPDATE schedule_solicitacao q SET schedule_id=m.novo_id
FROM ids_agendamentos m WHERE q.schedule_id=m.antigo_id AND m.antigo_id<>m.novo_id;

DELETE FROM config_schedule s USING ids_agendamentos m WHERE s.id=m.antigo_id AND m.antigo_id<>m.novo_id;

-- O histórico mantém fonte e categoria, associado agora à rotina unificada.
UPDATE processamento p SET rotina=m.nova FROM mapa_rotinas m WHERE p.rotina=m.antiga;

ALTER TABLE processamento ADD COLUMN processamento_pai_id uuid REFERENCES processamento(id);
CREATE INDEX ix_processamento_pai ON processamento(processamento_pai_id) WHERE processamento_pai_id IS NOT NULL;

CREATE OR REPLACE FUNCTION limpar_historico_cargas() RETURNS void LANGUAGE plpgsql AS $$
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

    -- Preserva também o processamento geral de qualquer origem ainda necessária.
    WITH RECURSIVE preservados(id) AS (
        SELECT p.id FROM processamento p
        WHERE p.status='INICIADO' OR p.concluido_em IS NULL OR p.concluido_em>=limite
            OR EXISTS (SELECT 1 FROM novo_estoque_carga c WHERE c.processamento_id=p.id)
            OR EXISTS (SELECT 1 FROM novo_estoque_custo_carga c WHERE c.processamento_id=p.id)
            OR EXISTS (SELECT 1 FROM novo_forecast_demanda_carga c WHERE c.processamento_id=p.id)
            OR EXISTS (SELECT 1 FROM anvisa_carga c WHERE c.processamento_id=p.id)
        UNION
        SELECT p.processamento_pai_id FROM processamento p JOIN preservados a ON a.id=p.id
        WHERE p.processamento_pai_id IS NOT NULL
    )
    DELETE FROM processamento p WHERE p.status<>'INICIADO' AND p.concluido_em<limite
        AND NOT EXISTS (SELECT 1 FROM preservados a WHERE a.id=p.id);
END $$;
