ALTER TABLE novo_estoque_empresa_origem ADD COLUMN id uuid;
UPDATE novo_estoque_empresa_origem o
SET id = s.id
FROM estoque_segregado_origem s
WHERE o.fonte = s.fonte AND o.codigo_empresa = s.codigo_empresa;
UPDATE novo_estoque_empresa_origem SET id = gen_random_uuid() WHERE id IS NULL;
ALTER TABLE novo_estoque_empresa_origem
    ALTER COLUMN id SET DEFAULT gen_random_uuid(),
    ALTER COLUMN id SET NOT NULL,
    ADD CONSTRAINT uq_novo_estoque_empresa_origem_id UNIQUE (id);

ALTER TABLE estoque_segregado_catalogo
    DROP CONSTRAINT fk_estoque_segregado_catalogo_origem,
    ADD CONSTRAINT fk_estoque_segregado_catalogo_origem
        FOREIGN KEY (id_origem) REFERENCES novo_estoque_empresa_origem (id);

CREATE OR REPLACE VIEW novo_forecast_catalogo_segregado AS
SELECT c.id, c.id_origem AS id_empresa, o.fonte, o.codigo_empresa,
       c.cod_segregado, c.descricao, c.cod_ibge, c.cod_ibge IS NOT NULL AS ativo
FROM estoque_segregado_catalogo c
JOIN novo_estoque_empresa_origem o ON o.id = c.id_origem;

DROP TABLE estoque_segregado_origem RESTRICT;
ALTER TABLE estoque_segregado_catalogo DROP COLUMN ativo;
CREATE INDEX ix_estoque_segregado_catalogo_com_municipio
    ON estoque_segregado_catalogo (id_origem, cod_segregado)
    WHERE cod_ibge IS NOT NULL;
