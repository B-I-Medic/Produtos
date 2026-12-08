INSERT INTO config_schedule(id,job,cron,ativo,atualizado_em)
VALUES (gen_random_uuid(),'PRODUTOS_UFX','0 0 7,12 * * *',true,now()),
(gen_random_uuid(),'PRODUTOS_S00','0 0 7,12 * * *',true,now()),
(gen_random_uuid(),'PRODUTOS_IND','0 0 7,12 * * *',true,now()),
(gen_random_uuid(),'CUSTOS_UFX','0 0 7,12 * * *',true,now()),
(gen_random_uuid(),'CUSTOS_S00','0 0 7,12 * * *',true,now()),
(gen_random_uuid(),'CUSTOS_IND','0 0 7,12 * * *',true,now()),
(gen_random_uuid(),'ESTOQUE_UFX_INTERNO','0 0 7,12 * * *',true,now()),
(gen_random_uuid(),'ESTOQUE_UFX_SEGREGADO','0 0 7,12 * * *',true,now()),
(gen_random_uuid(),'ESTOQUE_UFX_VP','0 0 7,12 * * *',true,now()),
(gen_random_uuid(),'ESTOQUE_S00_INTERNO','0 0 7,12 * * *',true,now()),
(gen_random_uuid(),'ESTOQUE_S00_SEGREGADO','0 0 7,12 * * *',true,now()),
(gen_random_uuid(),'ESTOQUE_S00_ARMAZENADO','0 0 7,12 * * *',true,now()),
(gen_random_uuid(),'ESTOQUE_IND_INTERNO','0 0 7,12 * * *',true,now()),
(gen_random_uuid(),'DEMANDA_UFX','0 0 7,12 * * *',true,now())
ON CONFLICT (job) DO NOTHING;
UPDATE config_schedule SET cron='0 0 7,12 * * *' WHERE job='SINCRONIZAR_ESTOQUE_SEGREGADO';
CREATE TABLE schedule_solicitacao (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    schedule_id uuid NOT NULL REFERENCES config_schedule(id),
    solicitado_por uuid REFERENCES usuario(id) ON DELETE SET NULL,
    solicitado_em timestamptz NOT NULL DEFAULT now(),
    status text NOT NULL DEFAULT 'PENDENTE' CHECK(status IN ('PENDENTE','EM_EXECUCAO','CONCLUIDA','FALHOU')),
    iniciada_em timestamptz,
    concluido_em timestamptz,
    mensagem text
);
CREATE UNIQUE INDEX uq_schedule_solicitacao_pendente ON schedule_solicitacao(schedule_id)
    WHERE status IN ('PENDENTE','EM_EXECUCAO');
ALTER TABLE processamento ADD COLUMN solicitacao_id uuid REFERENCES schedule_solicitacao(id) ON DELETE SET NULL;
CREATE UNIQUE INDEX uq_processamento_solicitacao ON processamento(solicitacao_id) WHERE solicitacao_id IS NOT NULL;

ALTER TABLE config_schedule ADD COLUMN ultima_verificacao timestamptz NOT NULL DEFAULT now();
