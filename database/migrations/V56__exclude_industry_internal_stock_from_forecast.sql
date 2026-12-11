CREATE OR REPLACE VIEW novo_forecast_item_atual AS
WITH entradas AS (
    SELECT e.cod_ibge, e.cnpj_titular, e.codigo_produto,
           NULLIF(btrim(e.anvisa), '') AS anvisa,
           NULLIF(btrim(e.unidade_estoque), '') AS unidade_estoque,
           e.produto, e.quantidade AS estoque_total, 0::numeric AS demanda
    FROM novo_estoque_detalhe_atual e
    WHERE e.cod_ibge IS NOT NULL AND NOT e.vencido
      AND btrim(e.codigo_tipo) ~ '^[1]([.]0+)?$'
      AND NOT (
          e.fonte = 'IND'
          AND e.categoria = 'INTERNO'
          AND e.cnpj_titular IN ('31047312000184', '42313325000174')
      )

    UNION ALL

    SELECT d.cod_ibge, e.cnpj_titular, d.codigo_produto,
           NULLIF(btrim(p.anvisa), ''), NULLIF(btrim(p.unidade_estoque), ''),
           p.descricao, 0::numeric,
           0.20 * d.consumo_bloco_1 + 0.30 * d.consumo_bloco_2
               + 0.50 * d.consumo_bloco_3 + d.quantidade_orcamentos_aprovados
    FROM novo_forecast_demanda d
    JOIN novo_forecast_demanda_carga c ON c.id = d.carga_id AND c.publicada
    JOIN novo_estoque_empresa_origem e ON e.fonte = d.fonte AND e.codigo_empresa = d.codigo_empresa
    LEFT JOIN novo_estoque_produto p ON p.fonte = d.fonte
        AND p.codigo_empresa = d.codigo_empresa AND p.codigo_produto = d.codigo_produto
    WHERE btrim(p.codigo_tipo) ~ '^[1]([.]0+)?$'
), produtos AS (
    SELECT cod_ibge, cnpj_titular, codigo_produto, anvisa, unidade_estoque,
           array_agg(DISTINCT produto ORDER BY produto) FILTER (WHERE produto IS NOT NULL) AS descricoes_produto,
           sum(estoque_total) AS estoque_total, sum(demanda) AS demanda
    FROM entradas
    GROUP BY cod_ibge, cnpj_titular, codigo_produto, anvisa, unidade_estoque
)
SELECT p.cod_ibge, m.descricao AS municipio, p.cnpj_titular, e.descricao AS empresa,
       p.codigo_produto, p.anvisa, p.unidade_estoque, p.descricoes_produto,
       p.estoque_total, p.demanda, p.estoque_total - p.demanda AS necessidade
FROM produtos p
JOIN municipio m ON m.cod_ibge = p.cod_ibge
JOIN novo_estoque_empresa e ON e.cnpj = p.cnpj_titular;
