CREATE TABLE relatorio_realocacao_posicao (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    relatorio_id uuid NOT NULL REFERENCES relatorio_realocacao (id) ON DELETE CASCADE,
    codigo_ibge text NOT NULL,
    cnpj text NOT NULL,
    codigo_produto text NOT NULL,
    anvisa text NOT NULL,
    unidade text NOT NULL,
    empresa text,
    municipio text,
    descricoes text[],
    estoque numeric NOT NULL,
    demanda numeric NOT NULL,
    necessidade numeric NOT NULL,
    CONSTRAINT uq_relatorio_realocacao_posicao_chave
        UNIQUE (relatorio_id, codigo_ibge, cnpj, codigo_produto, anvisa, unidade),
    CONSTRAINT uq_relatorio_realocacao_posicao_relatorio_id
        UNIQUE (relatorio_id, id)
);

CREATE TABLE relatorio_realocacao_linha (
    relatorio_id uuid NOT NULL REFERENCES relatorio_realocacao (id) ON DELETE CASCADE,
    ordem integer NOT NULL CHECK (ordem > 0),
    origem_posicao_id bigint NOT NULL,
    destino_posicao_id bigint NOT NULL,
    quantidade numeric NOT NULL CHECK (quantidade > 0),
    disponibilidade text NOT NULL CHECK (disponibilidade IN ('COM_ESTOQUE', 'SOMENTE_COM_SOBRA')),
    CONSTRAINT pk_relatorio_realocacao_linha PRIMARY KEY (relatorio_id, ordem),
    CONSTRAINT fk_relatorio_realocacao_linha_origem
        FOREIGN KEY (relatorio_id, origem_posicao_id)
        REFERENCES relatorio_realocacao_posicao (relatorio_id, id) ON DELETE CASCADE,
    CONSTRAINT fk_relatorio_realocacao_linha_destino
        FOREIGN KEY (relatorio_id, destino_posicao_id)
        REFERENCES relatorio_realocacao_posicao (relatorio_id, id) ON DELETE CASCADE
);

CREATE TABLE relatorio_realocacao_saldo (
    relatorio_id uuid NOT NULL REFERENCES relatorio_realocacao (id) ON DELETE CASCADE,
    posicao_id bigint NOT NULL,
    papel text NOT NULL CHECK (papel IN ('ORIGEM', 'DESTINO')),
    ordem integer NOT NULL CHECK (ordem > 0),
    quantidade_planejada numeric NOT NULL,
    quantidade_restante numeric NOT NULL,
    necessidade_simulada numeric NOT NULL,
    CONSTRAINT pk_relatorio_realocacao_saldo PRIMARY KEY (relatorio_id, papel, ordem),
    CONSTRAINT uq_relatorio_realocacao_saldo_posicao UNIQUE (relatorio_id, papel, posicao_id),
    CONSTRAINT fk_relatorio_realocacao_saldo_posicao
        FOREIGN KEY (relatorio_id, posicao_id)
        REFERENCES relatorio_realocacao_posicao (relatorio_id, id) ON DELETE CASCADE
);

CREATE TEMP TABLE realocacao_posicao_backfill ON COMMIT DROP AS
SELECT r.id AS relatorio_id,
       p.posicao->'chave'->>'codigoIbge' AS codigo_ibge,
       p.posicao->'chave'->>'cnpj' AS cnpj,
       p.posicao->'chave'->>'codigoProduto' AS codigo_produto,
       p.posicao->'chave'->>'anvisa' AS anvisa,
       p.posicao->'chave'->>'unidade' AS unidade,
       p.posicao->>'empresa' AS empresa,
       p.posicao->>'municipio' AS municipio,
       CASE WHEN jsonb_typeof(p.posicao->'descricoes') = 'array' THEN
           ARRAY(SELECT jsonb_array_elements_text(p.posicao->'descricoes'))::text[]
           ELSE NULL::text[]
       END AS descricoes,
       (p.posicao->>'estoque')::numeric AS estoque,
       (p.posicao->>'demanda')::numeric AS demanda,
       (p.posicao->>'necessidade')::numeric AS necessidade
FROM relatorio_realocacao r
CROSS JOIN LATERAL (
    SELECT l.item->'origem' AS posicao
    FROM jsonb_array_elements(
        CASE WHEN jsonb_typeof(r.simulacao->'linhas') = 'array' THEN r.simulacao->'linhas' ELSE '[]'::jsonb END
    ) AS l(item)
    UNION ALL
    SELECT l.item->'destino' AS posicao
    FROM jsonb_array_elements(
        CASE WHEN jsonb_typeof(r.simulacao->'linhas') = 'array' THEN r.simulacao->'linhas' ELSE '[]'::jsonb END
    ) AS l(item)
    UNION ALL
    SELECT s.item->'posicao' AS posicao
    FROM jsonb_array_elements(
        CASE WHEN jsonb_typeof(r.simulacao->'origens') = 'array' THEN r.simulacao->'origens' ELSE '[]'::jsonb END
    ) AS s(item)
    UNION ALL
    SELECT s.item->'posicao' AS posicao
    FROM jsonb_array_elements(
        CASE WHEN jsonb_typeof(r.simulacao->'destinos') = 'array' THEN r.simulacao->'destinos' ELSE '[]'::jsonb END
    ) AS s(item)
) p
WHERE p.posicao IS NOT NULL AND jsonb_typeof(p.posicao) = 'object';

INSERT INTO relatorio_realocacao_posicao (
    relatorio_id, codigo_ibge, cnpj, codigo_produto, anvisa, unidade,
    empresa, municipio, descricoes, estoque, demanda, necessidade
)
SELECT DISTINCT ON (relatorio_id, codigo_ibge, cnpj, codigo_produto, anvisa, unidade)
       relatorio_id, codigo_ibge, cnpj, codigo_produto, anvisa, unidade,
       empresa, municipio, descricoes, estoque, demanda, necessidade
FROM realocacao_posicao_backfill
ORDER BY relatorio_id, codigo_ibge, cnpj, codigo_produto, anvisa, unidade;

INSERT INTO relatorio_realocacao_linha (
    relatorio_id, ordem, origem_posicao_id, destino_posicao_id, quantidade, disponibilidade
)
SELECT r.id,
       l.ordem::integer,
       origem.id,
       destino.id,
       (l.item->>'quantidade')::numeric,
       l.item->>'disponibilidade'
FROM relatorio_realocacao r
CROSS JOIN LATERAL jsonb_array_elements(
    CASE WHEN jsonb_typeof(r.simulacao->'linhas') = 'array' THEN r.simulacao->'linhas' ELSE '[]'::jsonb END
) WITH ORDINALITY AS l(item, ordem)
JOIN relatorio_realocacao_posicao origem
  ON origem.relatorio_id = r.id
 AND origem.codigo_ibge = l.item->'origem'->'chave'->>'codigoIbge'
 AND origem.cnpj = l.item->'origem'->'chave'->>'cnpj'
 AND origem.codigo_produto = l.item->'origem'->'chave'->>'codigoProduto'
 AND origem.anvisa = l.item->'origem'->'chave'->>'anvisa'
 AND origem.unidade = l.item->'origem'->'chave'->>'unidade'
JOIN relatorio_realocacao_posicao destino
  ON destino.relatorio_id = r.id
 AND destino.codigo_ibge = l.item->'destino'->'chave'->>'codigoIbge'
 AND destino.cnpj = l.item->'destino'->'chave'->>'cnpj'
 AND destino.codigo_produto = l.item->'destino'->'chave'->>'codigoProduto'
 AND destino.anvisa = l.item->'destino'->'chave'->>'anvisa'
 AND destino.unidade = l.item->'destino'->'chave'->>'unidade';

INSERT INTO relatorio_realocacao_saldo (
    relatorio_id, posicao_id, papel, ordem,
    quantidade_planejada, quantidade_restante, necessidade_simulada
)
SELECT r.id,
       posicao.id,
       saldo.papel,
       saldo.ordem::integer,
       (saldo.item->>'quantidadePlanejada')::numeric,
       (saldo.item->>'quantidadeRestante')::numeric,
       (saldo.item->>'necessidadeSimulada')::numeric
FROM relatorio_realocacao r
CROSS JOIN LATERAL (
    SELECT 'ORIGEM'::text AS papel, o.item, o.ordem
    FROM jsonb_array_elements(
        CASE WHEN jsonb_typeof(r.simulacao->'origens') = 'array' THEN r.simulacao->'origens' ELSE '[]'::jsonb END
    ) WITH ORDINALITY AS o(item, ordem)
    UNION ALL
    SELECT 'DESTINO'::text AS papel, d.item, d.ordem
    FROM jsonb_array_elements(
        CASE WHEN jsonb_typeof(r.simulacao->'destinos') = 'array' THEN r.simulacao->'destinos' ELSE '[]'::jsonb END
    ) WITH ORDINALITY AS d(item, ordem)
) saldo
JOIN relatorio_realocacao_posicao posicao
  ON posicao.relatorio_id = r.id
 AND posicao.codigo_ibge = saldo.item->'posicao'->'chave'->>'codigoIbge'
 AND posicao.cnpj = saldo.item->'posicao'->'chave'->>'cnpj'
 AND posicao.codigo_produto = saldo.item->'posicao'->'chave'->>'codigoProduto'
 AND posicao.anvisa = saldo.item->'posicao'->'chave'->>'anvisa'
 AND posicao.unidade = saldo.item->'posicao'->'chave'->>'unidade';

DO $$
DECLARE
    posicoes_esperadas bigint;
    linhas_esperadas bigint;
    saldos_esperados bigint;
BEGIN
    IF EXISTS (
        SELECT 1
        FROM realocacao_posicao_backfill
        GROUP BY relatorio_id, codigo_ibge, cnpj, codigo_produto, anvisa, unidade
        HAVING COUNT(DISTINCT jsonb_build_array(empresa, municipio, descricoes, estoque, demanda, necessidade)) > 1
    ) THEN
        RAISE EXCEPTION 'Há posições com retratos divergentes dentro de um relatório de realocação.';
    END IF;

    SELECT COUNT(*) INTO posicoes_esperadas
    FROM (
        SELECT DISTINCT relatorio_id, codigo_ibge, cnpj, codigo_produto, anvisa, unidade
        FROM realocacao_posicao_backfill
    ) posicoes;

    SELECT COALESCE(SUM(
        CASE WHEN jsonb_typeof(simulacao->'linhas') = 'array'
             THEN jsonb_array_length(simulacao->'linhas') ELSE 0 END
    ), 0) INTO linhas_esperadas
    FROM relatorio_realocacao;

    SELECT COALESCE(SUM(
        CASE WHEN jsonb_typeof(simulacao->'origens') = 'array'
             THEN jsonb_array_length(simulacao->'origens') ELSE 0 END
        + CASE WHEN jsonb_typeof(simulacao->'destinos') = 'array'
               THEN jsonb_array_length(simulacao->'destinos') ELSE 0 END
    ), 0) INTO saldos_esperados
    FROM relatorio_realocacao;

    IF posicoes_esperadas <> (SELECT COUNT(*) FROM relatorio_realocacao_posicao)
       OR linhas_esperadas <> (SELECT COUNT(*) FROM relatorio_realocacao_linha)
       OR saldos_esperados <> (SELECT COUNT(*) FROM relatorio_realocacao_saldo) THEN
        RAISE EXCEPTION 'A conversão dos relatórios de realocação não preservou todos os registros.';
    END IF;
END $$;

ALTER TABLE relatorio_realocacao DROP COLUMN simulacao;
