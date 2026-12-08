SELECT
    1 AS codigo_empresa_distribuidora,
    es.ESCDPR AS codigo_produto,
    es.ESNLTI AS codigo_lote_interno,
    es.ESCDNC AS codigo_local_segregado,
    t.TODESC AS topico_produto,
    l.L1NLTF AS codigo_lote_fabricante,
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
    es.ESQTDE AS quantidade_segregada,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEES01 es
LEFT JOIN SYSADM.VETEL101 l
  ON l.L1CDPR = es.ESCDPR
 AND l.L1NLTI = es.ESNLTI
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = es.ESCDPR
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 1
 AND c.PUCDPR = es.ESCDPR
WHERE es.ESQTDE <> 0

UNION ALL

SELECT
    3 AS codigo_empresa_distribuidora,
    es.ESCDPR AS codigo_produto,
    es.ESNLTI AS codigo_lote_interno,
    es.ESCDNC AS codigo_local_segregado,
    t.TODESC AS topico_produto,
    l.L1NLTF AS codigo_lote_fabricante,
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
    es.ESQTDE AS quantidade_segregada,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEES03 es
LEFT JOIN SYSADM.VETEL103 l
  ON l.L1CDPR = es.ESCDPR
 AND l.L1NLTI = es.ESNLTI
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = es.ESCDPR
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 3
 AND c.PUCDPR = es.ESCDPR
WHERE es.ESQTDE <> 0

UNION ALL

SELECT
    4 AS codigo_empresa_distribuidora,
    es.ESCDPR AS codigo_produto,
    es.ESNLTI AS codigo_lote_interno,
    es.ESCDNC AS codigo_local_segregado,
    t.TODESC AS topico_produto,
    l.L1NLTF AS codigo_lote_fabricante,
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
    es.ESQTDE AS quantidade_segregada,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEES04 es
LEFT JOIN SYSADM.VETEL104 l
  ON l.L1CDPR = es.ESCDPR
 AND l.L1NLTI = es.ESNLTI
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = es.ESCDPR
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 4
 AND c.PUCDPR = es.ESCDPR
WHERE es.ESQTDE <> 0

UNION ALL

SELECT
    5 AS codigo_empresa_distribuidora,
    es.ESCDPR AS codigo_produto,
    es.ESNLTI AS codigo_lote_interno,
    es.ESCDNC AS codigo_local_segregado,
    t.TODESC AS topico_produto,
    l.L1NLTF AS codigo_lote_fabricante,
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
    es.ESQTDE AS quantidade_segregada,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEES05 es
LEFT JOIN SYSADM.VETEL105 l
  ON l.L1CDPR = es.ESCDPR
 AND l.L1NLTI = es.ESNLTI
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = es.ESCDPR
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 5
 AND c.PUCDPR = es.ESCDPR
WHERE es.ESQTDE <> 0

UNION ALL

SELECT
    6 AS codigo_empresa_distribuidora,
    es.ESCDPR AS codigo_produto,
    es.ESNLTI AS codigo_lote_interno,
    es.ESCDNC AS codigo_local_segregado,
    t.TODESC AS topico_produto,
    l.L1NLTF AS codigo_lote_fabricante,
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
    es.ESQTDE AS quantidade_segregada,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEES06 es
LEFT JOIN SYSADM.VETEL106 l
  ON l.L1CDPR = es.ESCDPR
 AND l.L1NLTI = es.ESNLTI
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = es.ESCDPR
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 6
 AND c.PUCDPR = es.ESCDPR
WHERE es.ESQTDE <> 0

UNION ALL

SELECT
    7 AS codigo_empresa_distribuidora,
    es.ESCDPR AS codigo_produto,
    es.ESNLTI AS codigo_lote_interno,
    es.ESCDNC AS codigo_local_segregado,
    t.TODESC AS topico_produto,
    l.L1NLTF AS codigo_lote_fabricante,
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
    es.ESQTDE AS quantidade_segregada,
    p.PRUNID AS unidade_medida,
    p.PRVRCM AS custo_medio_unitario
FROM SYSADM.VETEES07 es
LEFT JOIN SYSADM.VETEL107 l
  ON l.L1CDPR = es.ESCDPR
 AND l.L1NLTI = es.ESNLTI
LEFT JOIN SYSADM.VETEPR07 p
  ON p.PRCDPR = es.ESCDPR
LEFT JOIN SYSADM.VETETP07 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO07 t
  ON t.TOCODI = tp.TPCDTO
WHERE es.ESQTDE <> 0

UNION ALL

SELECT
    8 AS codigo_empresa_distribuidora,
    es.ESCDPR AS codigo_produto,
    es.ESNLTI AS codigo_lote_interno,
    es.ESCDNC AS codigo_local_segregado,
    t.TODESC AS topico_produto,
    l.L1NLTF AS codigo_lote_fabricante,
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
    es.ESQTDE AS quantidade_segregada,
    p.PRUNID AS unidade_medida,
    p.PRVRCM AS custo_medio_unitario
FROM SYSADM.VETEES08 es
LEFT JOIN SYSADM.VETEL108 l
  ON l.L1CDPR = es.ESCDPR
 AND l.L1NLTI = es.ESNLTI
LEFT JOIN SYSADM.VETEPR08 p
  ON p.PRCDPR = es.ESCDPR
LEFT JOIN SYSADM.VETETP08 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO08 t
  ON t.TOCODI = tp.TPCDTO
WHERE es.ESQTDE <> 0

UNION ALL

SELECT
    11 AS codigo_empresa_distribuidora,
    es.ESCDPR AS codigo_produto,
    es.ESNLTI AS codigo_lote_interno,
    es.ESCDNC AS codigo_local_segregado,
    t.TODESC AS topico_produto,
    l.L1NLTF AS codigo_lote_fabricante,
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
    es.ESQTDE AS quantidade_segregada,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEES11 es
LEFT JOIN SYSADM.VETEL111 l
  ON l.L1CDPR = es.ESCDPR
 AND l.L1NLTI = es.ESNLTI
LEFT JOIN SYSADM.VETEPR10 p
  ON p.PRCDPR = es.ESCDPR
LEFT JOIN SYSADM.VETETP10 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO10 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 11
 AND c.PUCDPR = es.ESCDPR
WHERE es.ESQTDE <> 0

UNION ALL

SELECT
    13 AS codigo_empresa_distribuidora,
    es.ESCDPR AS codigo_produto,
    es.ESNLTI AS codigo_lote_interno,
    es.ESCDNC AS codigo_local_segregado,
    t.TODESC AS topico_produto,
    l.L1NLTF AS codigo_lote_fabricante,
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
    es.ESQTDE AS quantidade_segregada,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEES13 es
LEFT JOIN SYSADM.VETEL113 l
  ON l.L1CDPR = es.ESCDPR
 AND l.L1NLTI = es.ESNLTI
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = es.ESCDPR
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 13
 AND c.PUCDPR = es.ESCDPR
WHERE es.ESQTDE <> 0;
