-- Saldo por lote candidato. Conciliar L3QTES com VPQTSE antes de integrar.
SELECT
    1 AS codigo_empresa_distribuidora,
    cl.CLCMFI AS codigo_ibge_cliente,
    l3.L3CODI AS codigo_produto,
    l3.L3NLII AS codigo_lote_interno,
    va.VANUME AS numero_vale,
    t.TODESC AS topico_produto,
    l1.L1NLTF AS codigo_lote_fabricante,
    CASE
        WHEN l1.L1DTVL_A BETWEEN 1000 AND 9999
         AND l1.L1DTVL_M BETWEEN 1 AND 12
         AND l1.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l1.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l1.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l1.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l1.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l1.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l3.L3QTES AS quantidade_vp,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL301 l3
JOIN SYSADM.VETEVA01 va
  ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL01 cl
  ON cl.CLCODI = va.VACODC
 AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL101 l1
  ON l1.L1CDPR = l3.L3CODI
 AND l1.L1NLTI = l3.L3NLII
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = l3.L3CODI
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 1
 AND c.PUCDPR = l3.L3CODI
WHERE va.VATIPO = 'VP'
  AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2
  AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP01 vp
      WHERE vp.VPNUME = va.VANUME
        AND vp.VPCODP = l3.L3CODI
        AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT
    3 AS codigo_empresa_distribuidora,
    cl.CLCMFI AS codigo_ibge_cliente,
    l3.L3CODI AS codigo_produto,
    l3.L3NLII AS codigo_lote_interno,
    va.VANUME AS numero_vale,
    t.TODESC AS topico_produto,
    l1.L1NLTF AS codigo_lote_fabricante,
    CASE
        WHEN l1.L1DTVL_A BETWEEN 1000 AND 9999
         AND l1.L1DTVL_M BETWEEN 1 AND 12
         AND l1.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l1.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l1.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l1.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l1.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l1.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l3.L3QTES AS quantidade_vp,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL303 l3
JOIN SYSADM.VETEVA03 va
  ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL01 cl
  ON cl.CLCODI = va.VACODC
 AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL103 l1
  ON l1.L1CDPR = l3.L3CODI
 AND l1.L1NLTI = l3.L3NLII
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = l3.L3CODI
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 3
 AND c.PUCDPR = l3.L3CODI
WHERE va.VATIPO = 'VP'
  AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2
  AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP03 vp
      WHERE vp.VPNUME = va.VANUME
        AND vp.VPCODP = l3.L3CODI
        AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT
    4 AS codigo_empresa_distribuidora,
    cl.CLCMFI AS codigo_ibge_cliente,
    l3.L3CODI AS codigo_produto,
    l3.L3NLII AS codigo_lote_interno,
    va.VANUME AS numero_vale,
    t.TODESC AS topico_produto,
    l1.L1NLTF AS codigo_lote_fabricante,
    CASE
        WHEN l1.L1DTVL_A BETWEEN 1000 AND 9999
         AND l1.L1DTVL_M BETWEEN 1 AND 12
         AND l1.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l1.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l1.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l1.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l1.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l1.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l3.L3QTES AS quantidade_vp,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL304 l3
JOIN SYSADM.VETEVA04 va
  ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL01 cl
  ON cl.CLCODI = va.VACODC
 AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL104 l1
  ON l1.L1CDPR = l3.L3CODI
 AND l1.L1NLTI = l3.L3NLII
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = l3.L3CODI
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 4
 AND c.PUCDPR = l3.L3CODI
WHERE va.VATIPO = 'VP'
  AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2
  AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP04 vp
      WHERE vp.VPNUME = va.VANUME
        AND vp.VPCODP = l3.L3CODI
        AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT
    5 AS codigo_empresa_distribuidora,
    cl.CLCMFI AS codigo_ibge_cliente,
    l3.L3CODI AS codigo_produto,
    l3.L3NLII AS codigo_lote_interno,
    va.VANUME AS numero_vale,
    t.TODESC AS topico_produto,
    l1.L1NLTF AS codigo_lote_fabricante,
    CASE
        WHEN l1.L1DTVL_A BETWEEN 1000 AND 9999
         AND l1.L1DTVL_M BETWEEN 1 AND 12
         AND l1.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l1.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l1.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l1.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l1.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l1.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l3.L3QTES AS quantidade_vp,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL305 l3
JOIN SYSADM.VETEVA05 va
  ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL01 cl
  ON cl.CLCODI = va.VACODC
 AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL105 l1
  ON l1.L1CDPR = l3.L3CODI
 AND l1.L1NLTI = l3.L3NLII
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = l3.L3CODI
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 5
 AND c.PUCDPR = l3.L3CODI
WHERE va.VATIPO = 'VP'
  AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2
  AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP05 vp
      WHERE vp.VPNUME = va.VANUME
        AND vp.VPCODP = l3.L3CODI
        AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT
    6 AS codigo_empresa_distribuidora,
    cl.CLCMFI AS codigo_ibge_cliente,
    l3.L3CODI AS codigo_produto,
    l3.L3NLII AS codigo_lote_interno,
    va.VANUME AS numero_vale,
    t.TODESC AS topico_produto,
    l1.L1NLTF AS codigo_lote_fabricante,
    CASE
        WHEN l1.L1DTVL_A BETWEEN 1000 AND 9999
         AND l1.L1DTVL_M BETWEEN 1 AND 12
         AND l1.L1DTVL_D BETWEEN 1 AND 31
        THEN CAST(l1.L1DTVL_A AS VARCHAR(4)) || '-'
          || CASE WHEN l1.L1DTVL_M < 10 THEN '0' ELSE '' END
          || CAST(l1.L1DTVL_M AS VARCHAR(2)) || '-'
          || CASE WHEN l1.L1DTVL_D < 10 THEN '0' ELSE '' END
          || CAST(l1.L1DTVL_D AS VARCHAR(2))
        ELSE NULL
    END AS data_validade,
    l3.L3QTES AS quantidade_vp,
    p.PRUNID AS unidade_medida,
    c.PUVRCM AS custo_medio_unitario
FROM SYSADM.VETEL306 l3
JOIN SYSADM.VETEVA06 va
  ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL01 cl
  ON cl.CLCODI = va.VACODC
 AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL106 l1
  ON l1.L1CDPR = l3.L3CODI
 AND l1.L1NLTI = l3.L3NLII
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = l3.L3CODI
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 6
 AND c.PUCDPR = l3.L3CODI
WHERE va.VATIPO = 'VP'
  AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2
  AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP06 vp
      WHERE vp.VPNUME = va.VANUME
        AND vp.VPCODP = l3.L3CODI
        AND vp.VPQTSE <> 0
  );
