CREATE TABLE novo_estoque_produto (
    fonte text NOT NULL,
    codigo_empresa text NOT NULL,
    codigo_produto text NOT NULL CHECK (btrim(codigo_produto) <> ''),
    descricao text,
    anvisa text,
    unidade_estoque text,
    codigo_tipo text,
    descricao_tipo text,
    topico text,
    atualizado_em timestamptz NOT NULL,
    ativo boolean NOT NULL DEFAULT true,
    PRIMARY KEY (fonte, codigo_empresa, codigo_produto),
    FOREIGN KEY (fonte, codigo_empresa)
        REFERENCES novo_estoque_empresa_origem (fonte, codigo_empresa)
);
