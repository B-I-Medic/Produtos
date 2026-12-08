CREATE TABLE novo_estoque_custo_carga (
    id uuid PRIMARY KEY,
    fonte text NOT NULL CHECK (fonte IN ('UFX', 'S00', 'IND')),
    referencia_em timestamptz NOT NULL,
    publicada boolean NOT NULL DEFAULT false,
    UNIQUE (id, fonte)
);

CREATE UNIQUE INDEX uq_novo_estoque_custo_publicado
    ON novo_estoque_custo_carga (fonte) WHERE publicada;

CREATE TABLE novo_estoque_custo_medio (
    carga_id uuid NOT NULL,
    fonte text NOT NULL,
    codigo_empresa text NOT NULL,
    codigo_produto text NOT NULL CHECK (btrim(codigo_produto) <> ''),
    custo_unitario numeric NOT NULL,
    PRIMARY KEY (carga_id, codigo_empresa, codigo_produto),
    FOREIGN KEY (carga_id, fonte) REFERENCES novo_estoque_custo_carga (id, fonte),
    FOREIGN KEY (fonte, codigo_empresa) REFERENCES novo_estoque_empresa_origem (fonte, codigo_empresa)
);

CREATE VIEW novo_estoque_posicao_valorada_atual AS
SELECT p.*, origem.fonte AS fonte_custo, origem.codigo_empresa AS codigo_empresa_custo,
       cc.id AS custo_carga_id, cc.referencia_em AS custo_referencia_em,
       custo.custo_unitario, p.quantidade * custo.custo_unitario AS valor_estoque
FROM novo_estoque_posicao_atual p
JOIN novo_estoque_empresa_origem e ON e.fonte = p.fonte AND e.codigo_empresa = p.codigo_empresa
JOIN novo_estoque_empresa titular ON titular.cnpj = e.cnpj_titular
LEFT JOIN novo_estoque_empresa_origem origem ON origem.cnpj_titular = e.cnpj_titular
    AND origem.fonte = CASE
        WHEN p.fonte = 'S00' AND p.categoria = 'ARMAZENADO'
            THEN CASE titular.tipo WHEN 'DISTRIBUIDORA' THEN 'UFX' WHEN 'INDUSTRIA' THEN 'IND' END
        ELSE p.fonte
    END
    AND (origem.fonte <> p.fonte OR origem.codigo_empresa = p.codigo_empresa)
LEFT JOIN novo_estoque_custo_carga cc ON cc.fonte = origem.fonte AND cc.publicada
LEFT JOIN novo_estoque_custo_medio custo ON custo.carga_id = cc.id
    AND custo.codigo_empresa = origem.codigo_empresa AND custo.codigo_produto = p.codigo_produto;
