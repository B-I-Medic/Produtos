-- Saldo por lote candidato. Conciliar L3QTES com VPQTSE antes de integrar.
SELECT
    7 AS codigo_empresa_distribuidora,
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
    p.PRVRCM AS custo_medio_unitario
FROM SYSADM.VETEL307 l3
JOIN SYSADM.VETEVA07 va
  ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL07 cl
  ON cl.CLCODI = va.VACODC
 AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL107 l1
  ON l1.L1CDPR = l3.L3CODI
 AND l1.L1NLTI = l3.L3NLII
LEFT JOIN SYSADM.VETEPR07 p
  ON p.PRCDPR = l3.L3CODI
LEFT JOIN SYSADM.VETETP07 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO07 t
  ON t.TOCODI = tp.TPCDTO
WHERE va.VATIPO = 'VP'
  AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2
  AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP07 vp
      WHERE vp.VPNUME = va.VANUME
        AND vp.VPCODP = l3.L3CODI
        AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT
    8 AS codigo_empresa_distribuidora,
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
    p.PRVRCM AS custo_medio_unitario
FROM SYSADM.VETEL308 l3
JOIN SYSADM.VETEVA08 va
  ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL08 cl
  ON cl.CLCODI = va.VACODC
 AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL108 l1
  ON l1.L1CDPR = l3.L3CODI
 AND l1.L1NLTI = l3.L3NLII
LEFT JOIN SYSADM.VETEPR08 p
  ON p.PRCDPR = l3.L3CODI
LEFT JOIN SYSADM.VETETP08 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO08 t
  ON t.TOCODI = tp.TPCDTO
WHERE va.VATIPO = 'VP'
  AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2
  AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP08 vp
      WHERE vp.VPNUME = va.VANUME
        AND vp.VPCODP = l3.L3CODI
        AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT
    11 AS codigo_empresa_distribuidora,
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
FROM SYSADM.VETEL311 l3
JOIN SYSADM.VETEVA11 va
  ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL10 cl
  ON cl.CLCODI = va.VACODC
 AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL111 l1
  ON l1.L1CDPR = l3.L3CODI
 AND l1.L1NLTI = l3.L3NLII
LEFT JOIN SYSADM.VETEPR10 p
  ON p.PRCDPR = l3.L3CODI
LEFT JOIN SYSADM.VETETP10 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO10 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 11
 AND c.PUCDPR = l3.L3CODI
WHERE va.VATIPO = 'VP'
  AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2
  AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP11 vp
      WHERE vp.VPNUME = va.VANUME
        AND vp.VPCODP = l3.L3CODI
        AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT
    13 AS codigo_empresa_distribuidora,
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
FROM SYSADM.VETEL313 l3
JOIN SYSADM.VETEVA13 va
  ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL01 cl
  ON cl.CLCODI = va.VACODC
 AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL113 l1
  ON l1.L1CDPR = l3.L3CODI
 AND l1.L1NLTI = l3.L3NLII
LEFT JOIN SYSADM.VETEPR01 p
  ON p.PRCDPR = l3.L3CODI
LEFT JOIN SYSADM.VETETP01 tp
  ON tp.TPCODI = p.PRTPPR
LEFT JOIN SYSADM.VETETO01 t
  ON t.TOCODI = tp.TPCDTO
LEFT JOIN SYSADM.VETEPU c
  ON c.PUCDUS = 13
 AND c.PUCDPR = l3.L3CODI
WHERE va.VATIPO = 'VP'
  AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2
  AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP13 vp
      WHERE vp.VPNUME = va.VANUME
        AND vp.VPCODP = l3.L3CODI
        AND vp.VPQTSE <> 0
  );
