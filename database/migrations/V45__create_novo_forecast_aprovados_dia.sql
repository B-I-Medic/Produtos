ALTER TABLE novo_forecast_demanda_carga
    ADD COLUMN possui_aprovados_diarios boolean NOT NULL DEFAULT false;

CREATE TABLE novo_forecast_aprovado_dia (
    carga_id uuid NOT NULL REFERENCES novo_forecast_demanda_carga (id),
    codigo_empresa text NOT NULL,
    codigo_produto text NOT NULL,
    cod_ibge text,
    data_prevista date NOT NULL,
    quantidade numeric NOT NULL,
    UNIQUE NULLS NOT DISTINCT (carga_id, codigo_empresa, codigo_produto, cod_ibge, data_prevista)
);
