-- Saldo disponivel candidato. Confirmar o recorte de estoque proprio com o ERP
-- antes de consolidar com S00.
SELECT s.codigo_empresa, s.codigo_ibge, s.codigo_produto,
       p.PRUNET AS unidade_estoque, s.codigo_lote_interno,
       s.codigo_lote_fornecedor, s.data_validade, s.localizacao_erp,
       s.quantidade_disponivel
FROM (
    SELECT K4CDUS AS codigo_empresa,
           CASE K4CDUS WHEN '01' THEN '3513108' WHEN '10' THEN '4208203' END AS codigo_ibge,
           K4CDPR AS codigo_produto, K4LTIN AS codigo_lote_interno,
           K4LTFN AS codigo_lote_fornecedor, K4DTVA AS data_validade,
           K4LOCA AS localizacao_erp,
           SUM(K4QTDI) AS quantidade_disponivel
    FROM dbrnv.tbk4
    WHERE K4CDUS IN ('01', '10')
    GROUP BY K4CDUS, K4CDPR, K4LTIN, K4LTFN, K4DTVA, K4LOCA
    HAVING SUM(K4QTDI) <> 0
) s
LEFT JOIN (
    SELECT '01' AS codigo_empresa, PRCDPR, PRUNET FROM dbrnv.erpr01ms
    UNION ALL
    SELECT '10', PRCDPR, PRUNET FROM dbrnv.erpr10ms
) p ON p.codigo_empresa = s.codigo_empresa
   AND p.PRCDPR = s.codigo_produto;
