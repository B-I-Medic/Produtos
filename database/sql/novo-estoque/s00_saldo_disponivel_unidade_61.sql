SELECT
    61 AS codigo_unidade_surgilog,
    62 AS codigo_empresa,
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
FROM SYSADM.VETEL162 l
LEFT JOIN SYSADM.VETEPR02 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP02 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO02 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 62
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    61 AS codigo_unidade_surgilog,
    63 AS codigo_empresa,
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
FROM SYSADM.VETEL163 l
LEFT JOIN SYSADM.VETEPR03 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP03 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO03 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 63
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    61 AS codigo_unidade_surgilog,
    64 AS codigo_empresa,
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
FROM SYSADM.VETEL164 l
LEFT JOIN SYSADM.VETEPR04 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP04 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO04 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 64
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    61 AS codigo_unidade_surgilog,
    66 AS codigo_empresa,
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
FROM SYSADM.VETEL166 l
LEFT JOIN SYSADM.VETEPR06 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP06 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO06 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 66
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    61 AS codigo_unidade_surgilog,
    67 AS codigo_empresa,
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
FROM SYSADM.VETEL167 l
LEFT JOIN SYSADM.VETEPR07 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP07 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO07 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 67
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    61 AS codigo_unidade_surgilog,
    68 AS codigo_empresa,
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
FROM SYSADM.VETEL168 l
LEFT JOIN SYSADM.VETEPR08 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP08 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO08 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 68
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    61 AS codigo_unidade_surgilog,
    69 AS codigo_empresa,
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
FROM SYSADM.VETEL169 l
LEFT JOIN SYSADM.VETEPR09 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP09 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO09 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 69
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    61 AS codigo_unidade_surgilog,
    70 AS codigo_empresa,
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
FROM SYSADM.VETEL170 l
LEFT JOIN SYSADM.VETEPR10 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP10 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO10 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 70
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    61 AS codigo_unidade_surgilog,
    71 AS codigo_empresa,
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
FROM SYSADM.VETEL171 l
LEFT JOIN SYSADM.VETEPR11 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP11 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO11 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 71
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0
;
