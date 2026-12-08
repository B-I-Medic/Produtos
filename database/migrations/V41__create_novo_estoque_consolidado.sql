CREATE VIEW novo_estoque_detalhe_atual AS
SELECT p.id AS posicao_id, p.carga_id, p.referencia_em, p.fonte, p.codigo_empresa,
       e.cnpj_titular, titular.descricao AS empresa, e.cnpj_unidade,
       local.descricao AS unidade_armazenadora,
       p.cod_ibge, p.municipio, p.categoria,
       p.codigo_produto, produto.descricao AS produto, produto.anvisa, produto.unidade_estoque,
       produto.codigo_tipo, produto.descricao_tipo, produto.topico,
       produto.codigo_produto IS NOT NULL AS tem_cadastro_produto,
       p.lote_id, lote.codigo_interno AS lote_interno,
       lote.codigo_fabricante AS lote_fabricante, lote.validade,
       (lote.codigo_interno IS NULL AND lote.codigo_fabricante IS NULL) AS sem_lote,
       lote.validade IS NULL AS sem_validade,
       COALESCE(lote.validade < (now() AT TIME ZONE 'America/Sao_Paulo')::date, false) AS vencido,
       p.codigo_local_segregado, p.quantidade,
       p.fonte_custo, p.codigo_empresa_custo, p.custo_carga_id,
       p.custo_referencia_em, p.custo_unitario, p.valor_estoque
FROM novo_estoque_posicao_valorada_atual p
JOIN novo_estoque_empresa_origem e ON e.fonte = p.fonte AND e.codigo_empresa = p.codigo_empresa
JOIN novo_estoque_empresa titular ON titular.cnpj = e.cnpj_titular
LEFT JOIN novo_estoque_empresa local ON p.categoria = 'ARMAZENADO' AND local.cnpj = e.cnpj_unidade
LEFT JOIN novo_estoque_produto produto ON produto.fonte = p.fonte
    AND produto.codigo_empresa = p.codigo_empresa AND produto.codigo_produto = p.codigo_produto
LEFT JOIN novo_estoque_lote lote ON lote.id = p.lote_id;

CREATE VIEW novo_estoque_consolidado_atual AS
SELECT cod_ibge, municipio, cnpj_titular, empresa, categoria,
       codigo_produto, anvisa, unidade_estoque, tem_cadastro_produto,
       array_agg(DISTINCT produto ORDER BY produto) FILTER (WHERE produto IS NOT NULL) AS descricoes_produto,
       array_agg(DISTINCT fonte ORDER BY fonte) AS fontes,
       count(*) AS total_posicoes,
       sum(quantidade) AS quantidade,
       COALESCE(sum(quantidade) FILTER (WHERE vencido), 0) AS quantidade_vencida,
       count(*) FILTER (WHERE sem_lote) AS posicoes_sem_lote,
       count(*) FILTER (WHERE sem_validade) AS posicoes_sem_validade,
       count(*) FILTER (WHERE custo_unitario IS NULL) AS posicoes_sem_custo,
       sum(valor_estoque) AS valor_estoque_com_custo
FROM novo_estoque_detalhe_atual
GROUP BY cod_ibge, municipio, cnpj_titular, empresa, categoria,
         codigo_produto, anvisa, unidade_estoque, tem_cadastro_produto;
