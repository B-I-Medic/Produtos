CREATE TABLE novo_estoque_carga (
    id uuid PRIMARY KEY,
    fonte text NOT NULL CHECK (fonte IN ('UFX', 'S00', 'IND')),
    categoria text NOT NULL CHECK (categoria IN ('INTERNO', 'ARMAZENADO', 'SEGREGADO', 'VP')),
    referencia_em timestamptz NOT NULL,
    publicada boolean NOT NULL DEFAULT false,
    UNIQUE (id, fonte)
);

CREATE UNIQUE INDEX uq_novo_estoque_carga_publicada
    ON novo_estoque_carga (fonte, categoria) WHERE publicada;

CREATE TABLE novo_estoque_lote (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    carga_id uuid NOT NULL,
    fonte text NOT NULL,
    codigo_empresa text NOT NULL,
    codigo_produto text NOT NULL,
    codigo_interno text,
    codigo_fabricante text,
    validade date,
    FOREIGN KEY (carga_id, fonte) REFERENCES novo_estoque_carga (id, fonte),
    FOREIGN KEY (fonte, codigo_empresa)
        REFERENCES novo_estoque_empresa_origem (fonte, codigo_empresa),
    UNIQUE (id, carga_id, codigo_empresa, codigo_produto),
    UNIQUE NULLS NOT DISTINCT
        (carga_id, codigo_empresa, codigo_produto, codigo_interno, codigo_fabricante, validade)
);

CREATE TABLE novo_estoque_posicao (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    carga_id uuid NOT NULL,
    fonte text NOT NULL,
    codigo_empresa text NOT NULL,
    codigo_produto text NOT NULL,
    cod_ibge text REFERENCES municipio (cod_ibge),
    lote_id bigint,
    codigo_local_segregado text,
    quantidade numeric NOT NULL CHECK (quantidade <> 0),
    FOREIGN KEY (carga_id, fonte) REFERENCES novo_estoque_carga (id, fonte),
    FOREIGN KEY (fonte, codigo_empresa)
        REFERENCES novo_estoque_empresa_origem (fonte, codigo_empresa),
    FOREIGN KEY (lote_id, carga_id, codigo_empresa, codigo_produto)
        REFERENCES novo_estoque_lote (id, carga_id, codigo_empresa, codigo_produto)
);

CREATE INDEX ix_novo_estoque_posicao_carga
    ON novo_estoque_posicao (carga_id, codigo_empresa, codigo_produto);
