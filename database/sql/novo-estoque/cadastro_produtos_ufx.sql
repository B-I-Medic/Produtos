-- Mapeamento: codigo de empresa no ERP -> cadastro_origem.
-- 01, 03, 04, 05, 06, 13 -> 01
-- 07 -> 07
-- 08 -> 08
-- 11 -> 10

SELECT 'UFX' AS fonte, '01' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR01 p
LEFT JOIN SYSADM.VETETP01 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t ON t.TOCODI = tp.TPCDTO

UNION ALL

SELECT 'UFX' AS fonte, '07' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR07 p
LEFT JOIN SYSADM.VETETP07 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO07 t ON t.TOCODI = tp.TPCDTO

UNION ALL

SELECT 'UFX' AS fonte, '08' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR08 p
LEFT JOIN SYSADM.VETETP08 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO08 t ON t.TOCODI = tp.TPCDTO

UNION ALL

SELECT 'UFX' AS fonte, '10' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR10 p
LEFT JOIN SYSADM.VETETP10 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO10 t ON t.TOCODI = tp.TPCDTO;
