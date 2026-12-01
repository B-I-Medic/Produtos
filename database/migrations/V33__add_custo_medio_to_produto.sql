ALTER TABLE produto
    ADD COLUMN custo_medio numeric;

INSERT INTO produto (
    viman,
    cod_empresa,
    cod_produto,
    descricao,
    marca,
    tipo,
    anvisa,
    situacao,
    criado_por,
    criado_em,
    custo_medio
)
SELECT
    produto_compartilhado.viman,
    empresa.cod_empresa,
    produto_compartilhado.cod_produto,
    produto_compartilhado.descricao,
    produto_compartilhado.marca,
    produto_compartilhado.tipo,
    produto_compartilhado.anvisa,
    produto_compartilhado.situacao,
    produto_compartilhado.criado_por,
    produto_compartilhado.criado_em,
    produto_compartilhado.custo_medio
FROM produto AS produto_compartilhado
CROSS JOIN LATERAL unnest(string_to_array(produto_compartilhado.cod_empresa, ',')) AS empresa(cod_empresa)
WHERE produto_compartilhado.viman = 'UFX'
  AND produto_compartilhado.cod_empresa = '01,03,04,05,06,13'
ON CONFLICT (viman, cod_empresa, cod_produto) DO NOTHING;

DELETE FROM produto
WHERE viman = 'UFX'
  AND cod_empresa = '01,03,04,05,06,13';
