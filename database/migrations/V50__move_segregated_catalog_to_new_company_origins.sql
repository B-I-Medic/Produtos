CREATE TABLE estoque_segregado_origem (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    fonte text NOT NULL,
    codigo_empresa text NOT NULL,
    habilitada boolean NOT NULL DEFAULT false,
    UNIQUE (fonte, codigo_empresa),
    FOREIGN KEY (fonte, codigo_empresa)
        REFERENCES novo_estoque_empresa_origem (fonte, codigo_empresa),
    CHECK (NOT habilitada OR fonte = 'UFX')
);

-- Preserva o identificador que os clientes da API já usam para filtrar empresas.
INSERT INTO estoque_segregado_origem (id, fonte, codigo_empresa, habilitada)
SELECT e.id, o.fonte, o.codigo_empresa, o.fonte = 'UFX' AND e.possui_estoque_segregado
FROM empresa e
JOIN novo_estoque_empresa_origem o ON o.fonte = e.viman AND o.codigo_empresa = e.codigo_empresa;

DROP TRIGGER tr_empresa_inativar_estoque_segregado_catalogo ON empresa;
DROP FUNCTION inativar_estoque_segregado_catalogo_empresa_desabilitada();
DROP TRIGGER tr_estoque_segregado_catalogo_empresa_habilitada ON estoque_segregado_catalogo;
DROP FUNCTION validar_estoque_segregado_catalogo_empresa_habilitada();

ALTER TABLE estoque_segregado_catalogo DROP CONSTRAINT fk_estoque_segregado_catalogo_empresa;
ALTER TABLE estoque_segregado_catalogo RENAME COLUMN id_empresa TO id_origem;
ALTER TABLE estoque_segregado_catalogo ADD CONSTRAINT fk_estoque_segregado_catalogo_origem
    FOREIGN KEY (id_origem) REFERENCES estoque_segregado_origem (id);

CREATE OR REPLACE VIEW novo_forecast_catalogo_segregado AS
SELECT c.id, c.id_origem AS id_empresa, o.fonte, o.codigo_empresa,
       c.cod_segregado, c.descricao, c.cod_ibge, c.ativo
FROM estoque_segregado_catalogo c
JOIN estoque_segregado_origem o ON o.id = c.id_origem AND o.habilitada;
