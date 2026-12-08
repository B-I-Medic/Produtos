SELECT '01' AS codigo_empresa, PRCDPR AS codigo_produto, PRCMED AS custo_unitario
FROM dbrnv.erpr01ms
WHERE PRCMED IS NOT NULL

UNION ALL
SELECT '10', PRCDPR, PRCMED
FROM dbrnv.erpr10ms
WHERE PRCMED IS NOT NULL;
