SELECT K4CDUS AS codigo_empresa, K4CDPR AS codigo_produto,
       K4LTIN AS codigo_lote_interno, K4LTFN AS codigo_lote_fabricante,
       YEAR(K4DTVA) AS ano_validade, MONTH(K4DTVA) AS mes_validade, DAY(K4DTVA) AS dia_validade,
       SUM(K4QTDI) AS quantidade
FROM dbrnv.tbk4
WHERE K4CDUS IN ('01', '10')
GROUP BY K4CDUS, K4CDPR, K4LTIN, K4LTFN, K4DTVA
HAVING SUM(K4QTDI) <> 0;
