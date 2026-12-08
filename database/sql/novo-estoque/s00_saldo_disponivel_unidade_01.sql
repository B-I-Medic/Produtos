SELECT
    1 AS codigo_unidade_surgilog,
    2 AS codigo_empresa,
    3550308 AS codigo_ibge,
    l.L1CDPR AS codigo_produto,
    t.TODESC AS topico_produto,
    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,
    CASE
        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999
         AND l.L1DTVL_M BETWEEN 1 AND 12
         AND l.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l.L1QTES AS quantidade_disponivel,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL102 l
LEFT JOIN SYSADM.VETEPR02 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP02 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO02 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 2
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    1 AS codigo_unidade_surgilog,
    3 AS codigo_empresa,
    3550308 AS codigo_ibge,
    l.L1CDPR AS codigo_produto,
    t.TODESC AS topico_produto,
    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,
    CASE
        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999
         AND l.L1DTVL_M BETWEEN 1 AND 12
         AND l.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l.L1QTES AS quantidade_disponivel,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL103 l
LEFT JOIN SYSADM.VETEPR03 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP03 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO03 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 3
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    1 AS codigo_unidade_surgilog,
    4 AS codigo_empresa,
    3550308 AS codigo_ibge,
    l.L1CDPR AS codigo_produto,
    t.TODESC AS topico_produto,
    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,
    CASE
        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999
         AND l.L1DTVL_M BETWEEN 1 AND 12
         AND l.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l.L1QTES AS quantidade_disponivel,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL104 l
LEFT JOIN SYSADM.VETEPR04 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP04 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO04 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 4
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    1 AS codigo_unidade_surgilog,
    6 AS codigo_empresa,
    3550308 AS codigo_ibge,
    l.L1CDPR AS codigo_produto,
    t.TODESC AS topico_produto,
    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,
    CASE
        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999
         AND l.L1DTVL_M BETWEEN 1 AND 12
         AND l.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l.L1QTES AS quantidade_disponivel,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL106 l
LEFT JOIN SYSADM.VETEPR06 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP06 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO06 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 6
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    1 AS codigo_unidade_surgilog,
    7 AS codigo_empresa,
    3550308 AS codigo_ibge,
    l.L1CDPR AS codigo_produto,
    t.TODESC AS topico_produto,
    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,
    CASE
        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999
         AND l.L1DTVL_M BETWEEN 1 AND 12
         AND l.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l.L1QTES AS quantidade_disponivel,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL107 l
LEFT JOIN SYSADM.VETEPR07 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP07 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO07 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 7
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    1 AS codigo_unidade_surgilog,
    8 AS codigo_empresa,
    3550308 AS codigo_ibge,
    l.L1CDPR AS codigo_produto,
    t.TODESC AS topico_produto,
    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,
    CASE
        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999
         AND l.L1DTVL_M BETWEEN 1 AND 12
         AND l.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l.L1QTES AS quantidade_disponivel,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL108 l
LEFT JOIN SYSADM.VETEPR08 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP08 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO08 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 8
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    1 AS codigo_unidade_surgilog,
    9 AS codigo_empresa,
    3550308 AS codigo_ibge,
    l.L1CDPR AS codigo_produto,
    t.TODESC AS topico_produto,
    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,
    CASE
        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999
         AND l.L1DTVL_M BETWEEN 1 AND 12
         AND l.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l.L1QTES AS quantidade_disponivel,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL109 l
LEFT JOIN SYSADM.VETEPR09 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP09 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO09 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 9
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    1 AS codigo_unidade_surgilog,
    10 AS codigo_empresa,
    3550308 AS codigo_ibge,
    l.L1CDPR AS codigo_produto,
    t.TODESC AS topico_produto,
    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,
    CASE
        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999
         AND l.L1DTVL_M BETWEEN 1 AND 12
         AND l.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l.L1QTES AS quantidade_disponivel,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL110 l
LEFT JOIN SYSADM.VETEPR10 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP10 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO10 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 10
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    1 AS codigo_unidade_surgilog,
    11 AS codigo_empresa,
    3550308 AS codigo_ibge,
    l.L1CDPR AS codigo_produto,
    t.TODESC AS topico_produto,
    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,
    CASE
        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999
         AND l.L1DTVL_M BETWEEN 1 AND 12
         AND l.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l.L1QTES AS quantidade_disponivel,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL111 l
LEFT JOIN SYSADM.VETEPR11 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP11 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO11 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 11
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    1 AS codigo_unidade_surgilog,
    12 AS codigo_empresa,
    3550308 AS codigo_ibge,
    l.L1CDPR AS codigo_produto,
    t.TODESC AS topico_produto,
    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,
    CASE
        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999
         AND l.L1DTVL_M BETWEEN 1 AND 12
         AND l.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l.L1QTES AS quantidade_disponivel,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL112 l
LEFT JOIN SYSADM.VETEPR12 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP12 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO12 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 12
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0
;
