SELECT
    1 AS codigo_empresa_distribuidora,
    3513108 AS codigo_ibge,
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
FROM SYSADM.VETEL101 l
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 1
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    3 AS codigo_empresa_distribuidora,
    2927408 AS codigo_ibge,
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
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 3
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    4 AS codigo_empresa_distribuidora,
    2927408 AS codigo_ibge,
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
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 4
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    5 AS codigo_empresa_distribuidora,
    3543402 AS codigo_ibge,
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
FROM SYSADM.VETEL105 l
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 5
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    6 AS codigo_empresa_distribuidora,
    3304557 AS codigo_ibge,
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
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 6
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    7 AS codigo_empresa_distribuidora,
    3543402 AS codigo_ibge,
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
    p.PRVRCM AS custo_medio_unitario
FROM SYSADM.VETEL107 l
LEFT JOIN SYSADM.VETEPR07 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP07 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO07 t
  ON t.TOCODI = tp.TPCDTO
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    8 AS codigo_empresa_distribuidora,
    3543402 AS codigo_ibge,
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
    p.PRVRCM AS custo_medio_unitario
FROM SYSADM.VETEL108 l
LEFT JOIN SYSADM.VETEPR08 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP08 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO08 t
  ON t.TOCODI = tp.TPCDTO
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    11 AS codigo_empresa_distribuidora,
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
LEFT JOIN SYSADM.VETEPR10 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP10 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO10 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 11
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    13 AS codigo_empresa_distribuidora,
    5300108 AS codigo_ibge,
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
FROM SYSADM.VETEL113 l
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 13
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0
;
