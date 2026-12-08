SELECT '01' AS codigo_empresa, l3.L3CODI AS codigo_produto,
       l3.L3NLII AS codigo_lote_interno, l1.L1NLTF AS codigo_lote_fabricante,
       l1.L1DTVL_A AS ano_validade, l1.L1DTVL_M AS mes_validade, l1.L1DTVL_D AS dia_validade,
       cl.CLCMFI AS codigo_ibge, va.VANUME AS numero_vale, l3.L3QTES AS quantidade
FROM SYSADM.VETEL301 l3
JOIN SYSADM.VETEVA01 va ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL01 cl ON cl.CLCODI = va.VACODC AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL101 l1 ON l1.L1CDPR = l3.L3CODI AND l1.L1NLTI = l3.L3NLII
WHERE va.VATIPO = 'VP' AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2 AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP01 vp
      WHERE vp.VPNUME = va.VANUME AND vp.VPCODP = l3.L3CODI AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT '03' AS codigo_empresa, l3.L3CODI AS codigo_produto,
       l3.L3NLII AS codigo_lote_interno, l1.L1NLTF AS codigo_lote_fabricante,
       l1.L1DTVL_A AS ano_validade, l1.L1DTVL_M AS mes_validade, l1.L1DTVL_D AS dia_validade,
       cl.CLCMFI AS codigo_ibge, va.VANUME AS numero_vale, l3.L3QTES AS quantidade
FROM SYSADM.VETEL303 l3
JOIN SYSADM.VETEVA03 va ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL01 cl ON cl.CLCODI = va.VACODC AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL103 l1 ON l1.L1CDPR = l3.L3CODI AND l1.L1NLTI = l3.L3NLII
WHERE va.VATIPO = 'VP' AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2 AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP03 vp
      WHERE vp.VPNUME = va.VANUME AND vp.VPCODP = l3.L3CODI AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT '04' AS codigo_empresa, l3.L3CODI AS codigo_produto,
       l3.L3NLII AS codigo_lote_interno, l1.L1NLTF AS codigo_lote_fabricante,
       l1.L1DTVL_A AS ano_validade, l1.L1DTVL_M AS mes_validade, l1.L1DTVL_D AS dia_validade,
       cl.CLCMFI AS codigo_ibge, va.VANUME AS numero_vale, l3.L3QTES AS quantidade
FROM SYSADM.VETEL304 l3
JOIN SYSADM.VETEVA04 va ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL01 cl ON cl.CLCODI = va.VACODC AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL104 l1 ON l1.L1CDPR = l3.L3CODI AND l1.L1NLTI = l3.L3NLII
WHERE va.VATIPO = 'VP' AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2 AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP04 vp
      WHERE vp.VPNUME = va.VANUME AND vp.VPCODP = l3.L3CODI AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT '05' AS codigo_empresa, l3.L3CODI AS codigo_produto,
       l3.L3NLII AS codigo_lote_interno, l1.L1NLTF AS codigo_lote_fabricante,
       l1.L1DTVL_A AS ano_validade, l1.L1DTVL_M AS mes_validade, l1.L1DTVL_D AS dia_validade,
       cl.CLCMFI AS codigo_ibge, va.VANUME AS numero_vale, l3.L3QTES AS quantidade
FROM SYSADM.VETEL305 l3
JOIN SYSADM.VETEVA05 va ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL01 cl ON cl.CLCODI = va.VACODC AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL105 l1 ON l1.L1CDPR = l3.L3CODI AND l1.L1NLTI = l3.L3NLII
WHERE va.VATIPO = 'VP' AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2 AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP05 vp
      WHERE vp.VPNUME = va.VANUME AND vp.VPCODP = l3.L3CODI AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT '06' AS codigo_empresa, l3.L3CODI AS codigo_produto,
       l3.L3NLII AS codigo_lote_interno, l1.L1NLTF AS codigo_lote_fabricante,
       l1.L1DTVL_A AS ano_validade, l1.L1DTVL_M AS mes_validade, l1.L1DTVL_D AS dia_validade,
       cl.CLCMFI AS codigo_ibge, va.VANUME AS numero_vale, l3.L3QTES AS quantidade
FROM SYSADM.VETEL306 l3
JOIN SYSADM.VETEVA06 va ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL01 cl ON cl.CLCODI = va.VACODC AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL106 l1 ON l1.L1CDPR = l3.L3CODI AND l1.L1NLTI = l3.L3NLII
WHERE va.VATIPO = 'VP' AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2 AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP06 vp
      WHERE vp.VPNUME = va.VANUME AND vp.VPCODP = l3.L3CODI AND vp.VPQTSE <> 0
  );
