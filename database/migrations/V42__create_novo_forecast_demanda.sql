CREATE TABLE novo_forecast_demanda_carga (
    id uuid PRIMARY KEY,
    data_referencia date NOT NULL,
    publicada boolean NOT NULL DEFAULT false
);

CREATE UNIQUE INDEX uq_novo_forecast_demanda_publicada
    ON novo_forecast_demanda_carga (publicada) WHERE publicada;

CREATE TABLE novo_forecast_demanda (
    carga_id uuid NOT NULL REFERENCES novo_forecast_demanda_carga (id),
    fonte text NOT NULL CHECK (fonte = 'UFX'),
    codigo_empresa text NOT NULL,
    codigo_produto text NOT NULL,
    cod_ibge text,
    consumo_bloco_1 numeric NOT NULL,
    consumo_bloco_2 numeric NOT NULL,
    consumo_bloco_3 numeric NOT NULL,
    quantidade_orcamentos_aprovados numeric NOT NULL,
    FOREIGN KEY (fonte, codigo_empresa) REFERENCES novo_estoque_empresa_origem (fonte, codigo_empresa),
    UNIQUE NULLS NOT DISTINCT (carga_id, codigo_empresa, codigo_produto, cod_ibge)
);
