SELECT
    41 AS codigo_unidade_surgilog,
    42 AS codigo_empresa,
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
FROM SYSADM.VETEL142 l
LEFT JOIN SYSADM.VETEPR02 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP02 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO02 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 42
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    41 AS codigo_unidade_surgilog,
    43 AS codigo_empresa,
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
FROM SYSADM.VETEL143 l
LEFT JOIN SYSADM.VETEPR03 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP03 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO03 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 43
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    41 AS codigo_unidade_surgilog,
    44 AS codigo_empresa,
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
FROM SYSADM.VETEL144 l
LEFT JOIN SYSADM.VETEPR04 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP04 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO04 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 44
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    41 AS codigo_unidade_surgilog,
    46 AS codigo_empresa,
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
FROM SYSADM.VETEL146 l
LEFT JOIN SYSADM.VETEPR06 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP06 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO06 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 46
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    41 AS codigo_unidade_surgilog,
    47 AS codigo_empresa,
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
FROM SYSADM.VETEL147 l
LEFT JOIN SYSADM.VETEPR07 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP07 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO07 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 47
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    41 AS codigo_unidade_surgilog,
    48 AS codigo_empresa,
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
FROM SYSADM.VETEL148 l
LEFT JOIN SYSADM.VETEPR08 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP08 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO08 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 48
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    41 AS codigo_unidade_surgilog,
    49 AS codigo_empresa,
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
FROM SYSADM.VETEL149 l
LEFT JOIN SYSADM.VETEPR09 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP09 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO09 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 49
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    41 AS codigo_unidade_surgilog,
    50 AS codigo_empresa,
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
FROM SYSADM.VETEL150 l
LEFT JOIN SYSADM.VETEPR10 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP10 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO10 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 50
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    41 AS codigo_unidade_surgilog,
    51 AS codigo_empresa,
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
FROM SYSADM.VETEL151 l
LEFT JOIN SYSADM.VETEPR11 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP11 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO11 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 51
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0

UNION ALL

SELECT
    41 AS codigo_unidade_surgilog,
    52 AS codigo_empresa,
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
FROM SYSADM.VETEL152 l
LEFT JOIN SYSADM.VETEPR12 p
  ON p.PRCDPR = l.L1CDPR
LEFT JOIN SYSADM.VETETP12 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO12 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 52
 AND c.PUCDPR = l.L1CDPR
WHERE l.L1QTES <> 0
;
