-- Mapeamento: codigo de empresa no ERP -> cadastro_origem.
-- 01, 21, 41, 61 -> 01
-- 02, 22, 42, 62 -> 02
-- 03, 23, 43, 63 -> 03
-- 04, 24, 44, 64 -> 04
-- 06, 26, 46, 66 -> 06
-- 07, 27, 47, 67 -> 07
-- 08, 28, 48, 68 -> 08
-- 09, 29, 49, 69 -> 09
-- 10, 30, 50, 70 -> 10
-- 11, 31, 51, 71 -> 11
-- 12, 32, 52 -> 12

SELECT 'S00' AS fonte, '01' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR01 p
LEFT JOIN SYSADM.VETETP01 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t ON t.TOCODI = tp.TPCDTO

UNION ALL

SELECT 'S00' AS fonte, '02' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR02 p
LEFT JOIN SYSADM.VETETP02 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO02 t ON t.TOCODI = tp.TPCDTO

UNION ALL

SELECT 'S00' AS fonte, '03' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR03 p
LEFT JOIN SYSADM.VETETP03 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO03 t ON t.TOCODI = tp.TPCDTO

UNION ALL

SELECT 'S00' AS fonte, '04' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR04 p
LEFT JOIN SYSADM.VETETP04 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO04 t ON t.TOCODI = tp.TPCDTO

UNION ALL

SELECT 'S00' AS fonte, '06' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR06 p
LEFT JOIN SYSADM.VETETP06 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO06 t ON t.TOCODI = tp.TPCDTO

UNION ALL

SELECT 'S00' AS fonte, '07' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR07 p
LEFT JOIN SYSADM.VETETP07 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO07 t ON t.TOCODI = tp.TPCDTO

UNION ALL

SELECT 'S00' AS fonte, '08' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR08 p
LEFT JOIN SYSADM.VETETP08 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO08 t ON t.TOCODI = tp.TPCDTO

UNION ALL

SELECT 'S00' AS fonte, '09' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR09 p
LEFT JOIN SYSADM.VETETP09 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO09 t ON t.TOCODI = tp.TPCDTO

UNION ALL

SELECT 'S00' AS fonte, '10' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR10 p
LEFT JOIN SYSADM.VETETP10 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO10 t ON t.TOCODI = tp.TPCDTO

UNION ALL

SELECT 'S00' AS fonte, '11' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR11 p
LEFT JOIN SYSADM.VETETP11 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO11 t ON t.TOCODI = tp.TPCDTO

UNION ALL

SELECT 'S00' AS fonte, '12' AS cadastro_origem,
       TRIM(p.PRCDPR) AS codigo_produto, TRIM(p.PRNOME) AS descricao,
       TRIM(p.PRNRRG) AS anvisa, TRIM(p.PRUNID) AS unidade_estoque,
       p.PRTPRM AS codigo_tipo, TRIM(t.TODESC) AS topico
FROM SYSADM.VETEPR12 p
LEFT JOIN SYSADM.VETETP12 tp ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO12 t ON t.TOCODI = tp.TPCDTO;
