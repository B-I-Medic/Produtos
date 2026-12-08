-- Mapeamento: codigo de empresa no ERP -> cadastro_origem.
-- 01 -> 01
-- 10 -> 10

SELECT 'IND' AS fonte, '01' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRDESC) AS descricao,
       TRIM(p.PRANVI) AS anvisa, TRIM(p.PRUNET) AS unidade_estoque,
       p.PRINDT AS codigo_tipo, TRIM(t.TIDESC) AS descricao_tipo
FROM dbrnv.erpr01ms p
LEFT JOIN dbrnv.erti01ms t ON t.TICDTI = p.PRINDT

UNION ALL

SELECT 'IND' AS fonte, '10' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRDESC) AS descricao,
       TRIM(p.PRANVI) AS anvisa, TRIM(p.PRUNET) AS unidade_estoque,
       p.PRINDT AS codigo_tipo, TRIM(t.TIDESC) AS descricao_tipo
FROM dbrnv.erpr10ms p
LEFT JOIN dbrnv.erti01ms t ON t.TICDTI = p.PRINDT;
