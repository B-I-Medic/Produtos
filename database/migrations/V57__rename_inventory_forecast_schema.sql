CREATE TEMP TABLE mapa_nome_objeto (
    nome_antigo text PRIMARY KEY,
    nome_novo text NOT NULL
) ON COMMIT DROP;

INSERT INTO mapa_nome_objeto (nome_antigo, nome_novo) VALUES
    ('uq_novo_forecast_demanda_publicada', 'uq_carga_demanda_publicada'),
    ('uq_novo_estoque_custo_publicado', 'uq_carga_custo_medio_publicada'),
    ('novo_forecast_demanda_carga', 'carga_demanda'),
    ('novo_forecast_aprovado_dia', 'demanda_aprovada_dia'),
    ('novo_forecast_realocacao', 'relatorio_realocacao'),
    ('novo_forecast_catalogo_segregado', 'vw_catalogo_estoque_segregado'),
    ('novo_forecast_item_atual', 'vw_forecast_produto_atual'),
    ('novo_forecast_demanda', 'demanda_produto'),
    ('novo_estoque_posicao_valorada_atual', 'vw_estoque_posicao_valorada_atual'),
    ('novo_estoque_posicao_atual', 'vw_estoque_posicao_atual'),
    ('novo_estoque_consolidado_atual', 'vw_estoque_consolidado_atual'),
    ('novo_estoque_detalhe_atual', 'vw_estoque_detalhe_atual'),
    ('novo_estoque_empresa_origem', 'empresa_origem'),
    ('novo_estoque_custo_carga', 'carga_custo_medio'),
    ('novo_estoque_custo_medio', 'custo_medio_produto'),
    ('novo_estoque_empresa', 'empresa'),
    ('novo_estoque_produto', 'produto'),
    ('novo_estoque_carga', 'carga_estoque'),
    ('novo_estoque_lote', 'lote_estoque'),
    ('novo_estoque_posicao', 'posicao_estoque'),
    ('estoque_segregado_catalogo', 'catalogo_estoque_segregado'),
    ('config_schedule', 'agendamento_rotina'),
    ('schedule_solicitacao', 'agendamento_solicitacao'),
    ('schedule_id', 'agendamento_id');

ALTER TABLE novo_estoque_empresa RENAME TO empresa;
ALTER TABLE novo_estoque_empresa_origem RENAME TO empresa_origem;
ALTER TABLE novo_estoque_produto RENAME TO produto;
ALTER TABLE novo_estoque_carga RENAME TO carga_estoque;
ALTER TABLE novo_estoque_lote RENAME TO lote_estoque;
ALTER TABLE novo_estoque_posicao RENAME TO posicao_estoque;
ALTER TABLE novo_estoque_custo_carga RENAME TO carga_custo_medio;
ALTER TABLE novo_estoque_custo_medio RENAME TO custo_medio_produto;
ALTER TABLE novo_forecast_demanda_carga RENAME TO carga_demanda;
ALTER TABLE novo_forecast_demanda RENAME TO demanda_produto;
ALTER TABLE novo_forecast_aprovado_dia RENAME TO demanda_aprovada_dia;
ALTER TABLE novo_forecast_realocacao RENAME TO relatorio_realocacao;
ALTER TABLE estoque_segregado_catalogo RENAME TO catalogo_estoque_segregado;
ALTER TABLE config_schedule RENAME TO agendamento_rotina;
ALTER TABLE schedule_solicitacao RENAME TO agendamento_solicitacao;
ALTER TABLE agendamento_solicitacao RENAME COLUMN schedule_id TO agendamento_id;

ALTER VIEW novo_estoque_posicao_atual RENAME TO vw_estoque_posicao_atual;
ALTER VIEW novo_estoque_posicao_valorada_atual RENAME TO vw_estoque_posicao_valorada_atual;
ALTER VIEW novo_estoque_detalhe_atual RENAME TO vw_estoque_detalhe_atual;
ALTER VIEW novo_estoque_consolidado_atual RENAME TO vw_estoque_consolidado_atual;
ALTER VIEW novo_forecast_item_atual RENAME TO vw_forecast_produto_atual;
ALTER VIEW novo_forecast_catalogo_segregado RENAME TO vw_catalogo_estoque_segregado;

DO $$
DECLARE
    objeto record;
    nome_novo text;
    substituicao record;
BEGIN
    FOR objeto IN
        SELECT c.oid AS tabela_id, n.nspname AS esquema, c.relname AS tabela, k.conname AS nome
        FROM pg_constraint k
        JOIN pg_class c ON c.oid = k.conrelid
        JOIN pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public'
    LOOP
        nome_novo := objeto.nome;
        FOR substituicao IN
            SELECT m.nome_antigo, m.nome_novo FROM mapa_nome_objeto m ORDER BY length(m.nome_antigo) DESC
        LOOP
            nome_novo := replace(nome_novo, substituicao.nome_antigo, substituicao.nome_novo);
        END LOOP;

        IF nome_novo <> objeto.nome THEN
            IF EXISTS (SELECT 1 FROM pg_constraint WHERE conrelid = objeto.tabela_id AND conname = nome_novo) THEN
                RAISE EXCEPTION 'Nome de constraint já existe: %.%', objeto.tabela, nome_novo;
            END IF;
            EXECUTE format('ALTER TABLE %I.%I RENAME CONSTRAINT %I TO %I',
                objeto.esquema, objeto.tabela, objeto.nome, nome_novo);
        END IF;
    END LOOP;

    FOR objeto IN
        SELECT c.oid, n.nspname AS esquema, c.relname AS nome
        FROM pg_class c
        JOIN pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relkind = 'i'
    LOOP
        nome_novo := objeto.nome;
        FOR substituicao IN
            SELECT m.nome_antigo, m.nome_novo FROM mapa_nome_objeto m ORDER BY length(m.nome_antigo) DESC
        LOOP
            nome_novo := replace(nome_novo, substituicao.nome_antigo, substituicao.nome_novo);
        END LOOP;

        IF nome_novo <> objeto.nome THEN
            IF EXISTS (SELECT 1 FROM pg_class WHERE relnamespace = (SELECT oid FROM pg_namespace WHERE nspname = objeto.esquema)
                       AND relname = nome_novo) THEN
                RAISE EXCEPTION 'Nome de índice já existe: %.%', objeto.esquema, nome_novo;
            END IF;
            EXECUTE format('ALTER INDEX %I.%I RENAME TO %I', objeto.esquema, objeto.nome, nome_novo);
        END IF;
    END LOOP;

    FOR objeto IN
        SELECT c.oid, n.nspname AS esquema, c.relname AS nome
        FROM pg_class c
        JOIN pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relkind = 'S'
    LOOP
        nome_novo := objeto.nome;
        FOR substituicao IN
            SELECT m.nome_antigo, m.nome_novo FROM mapa_nome_objeto m ORDER BY length(m.nome_antigo) DESC
        LOOP
            nome_novo := replace(nome_novo, substituicao.nome_antigo, substituicao.nome_novo);
        END LOOP;

        IF nome_novo <> objeto.nome THEN
            IF EXISTS (SELECT 1 FROM pg_class WHERE relnamespace = (SELECT oid FROM pg_namespace WHERE nspname = objeto.esquema)
                       AND relname = nome_novo) THEN
                RAISE EXCEPTION 'Nome de sequência já existe: %.%', objeto.esquema, nome_novo;
            END IF;
            EXECUTE format('ALTER SEQUENCE %I.%I RENAME TO %I', objeto.esquema, objeto.nome, nome_novo);
        END IF;
    END LOOP;
END $$;

CREATE OR REPLACE FUNCTION limpar_historico_cargas() RETURNS void LANGUAGE plpgsql AS $$
DECLARE limite timestamptz := clock_timestamp() - interval '3 days';
BEGIN
    LOCK TABLE carga_estoque, carga_custo_medio, carga_demanda, anvisa_carga IN SHARE ROW EXCLUSIVE MODE;

    CREATE TEMP TABLE cargas_estoque_excluir ON COMMIT DROP AS
        SELECT c.id FROM carga_estoque c LEFT JOIN processamento p ON p.id=c.processamento_id
        WHERE NOT c.publicada AND coalesce(p.concluido_em,c.concluida_em,c.referencia_em) < limite
          AND (p.id IS NULL OR p.status <> 'INICIADO');
    DELETE FROM posicao_estoque WHERE carga_id IN (SELECT id FROM cargas_estoque_excluir);
    DELETE FROM lote_estoque WHERE carga_id IN (SELECT id FROM cargas_estoque_excluir);
    DELETE FROM carga_estoque WHERE id IN (SELECT id FROM cargas_estoque_excluir);

    CREATE TEMP TABLE cargas_custo_excluir ON COMMIT DROP AS
        SELECT c.id FROM carga_custo_medio c LEFT JOIN processamento p ON p.id=c.processamento_id
        WHERE NOT c.publicada AND coalesce(p.concluido_em,c.concluida_em,c.referencia_em) < limite
          AND (p.id IS NULL OR p.status <> 'INICIADO');
    DELETE FROM custo_medio_produto WHERE carga_id IN (SELECT id FROM cargas_custo_excluir);
    DELETE FROM carga_custo_medio WHERE id IN (SELECT id FROM cargas_custo_excluir);

    CREATE TEMP TABLE cargas_demanda_excluir ON COMMIT DROP AS
        SELECT c.id FROM carga_demanda c LEFT JOIN processamento p ON p.id=c.processamento_id
        WHERE NOT c.publicada AND coalesce(p.concluido_em,c.concluida_em,
              c.data_referencia::timestamp AT TIME ZONE 'America/Sao_Paulo') < limite
          AND (p.id IS NULL OR p.status <> 'INICIADO');
    DELETE FROM demanda_aprovada_dia WHERE carga_id IN (SELECT id FROM cargas_demanda_excluir);
    DELETE FROM demanda_produto WHERE carga_id IN (SELECT id FROM cargas_demanda_excluir);
    DELETE FROM carga_demanda WHERE id IN (SELECT id FROM cargas_demanda_excluir);

    DELETE FROM anvisa_carga c USING processamento p
        WHERE p.id=c.processamento_id AND NOT c.ativa AND p.status <> 'INICIADO'
          AND p.concluido_em < limite;

    WITH RECURSIVE preservados(id) AS (
        SELECT p.id FROM processamento p
        WHERE p.status='INICIADO' OR p.concluido_em IS NULL OR p.concluido_em>=limite
            OR EXISTS (SELECT 1 FROM carga_estoque c WHERE c.processamento_id=p.id)
            OR EXISTS (SELECT 1 FROM carga_custo_medio c WHERE c.processamento_id=p.id)
            OR EXISTS (SELECT 1 FROM carga_demanda c WHERE c.processamento_id=p.id)
            OR EXISTS (SELECT 1 FROM anvisa_carga c WHERE c.processamento_id=p.id)
        UNION
        SELECT p.processamento_pai_id FROM processamento p JOIN preservados a ON a.id=p.id
        WHERE p.processamento_pai_id IS NOT NULL
    )
    DELETE FROM processamento p WHERE p.status<>'INICIADO' AND p.concluido_em<limite
        AND NOT EXISTS (SELECT 1 FROM preservados a WHERE a.id=p.id);
END $$;
