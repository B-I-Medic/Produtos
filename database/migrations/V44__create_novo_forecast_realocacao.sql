CREATE TABLE novo_forecast_realocacao (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    nome text NOT NULL CHECK (length(btrim(nome)) BETWEEN 1 AND 150),
    criado_em timestamptz NOT NULL DEFAULT now(),
    autor_id uuid NOT NULL REFERENCES usuario (id),
    autor_nome text NOT NULL,
    simulacao jsonb NOT NULL
);

CREATE INDEX ix_novo_forecast_realocacao_autor
    ON novo_forecast_realocacao (autor_id, criado_em DESC, id DESC);
