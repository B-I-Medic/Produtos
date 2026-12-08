SELECT '07' AS codigo_empresa, l3.L3CODI AS codigo_produto,
       l3.L3NLII AS codigo_lote_interno, l1.L1NLTF AS codigo_lote_fabricante,
       l1.L1DTVL_A AS ano_validade, l1.L1DTVL_M AS mes_validade, l1.L1DTVL_D AS dia_validade,
       cl.CLCMFI AS codigo_ibge, va.VANUME AS numero_vale, l3.L3QTES AS quantidade
FROM SYSADM.VETEL307 l3
JOIN SYSADM.VETEVA07 va ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL07 cl ON cl.CLCODI = va.VACODC AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL107 l1 ON l1.L1CDPR = l3.L3CODI AND l1.L1NLTI = l3.L3NLII
WHERE va.VATIPO = 'VP' AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2 AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP07 vp
      WHERE vp.VPNUME = va.VANUME AND vp.VPCODP = l3.L3CODI AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT '08' AS codigo_empresa, l3.L3CODI AS codigo_produto,
       l3.L3NLII AS codigo_lote_interno, l1.L1NLTF AS codigo_lote_fabricante,
       l1.L1DTVL_A AS ano_validade, l1.L1DTVL_M AS mes_validade, l1.L1DTVL_D AS dia_validade,
       cl.CLCMFI AS codigo_ibge, va.VANUME AS numero_vale, l3.L3QTES AS quantidade
FROM SYSADM.VETEL308 l3
JOIN SYSADM.VETEVA08 va ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL08 cl ON cl.CLCODI = va.VACODC AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL108 l1 ON l1.L1CDPR = l3.L3CODI AND l1.L1NLTI = l3.L3NLII
WHERE va.VATIPO = 'VP' AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2 AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP08 vp
      WHERE vp.VPNUME = va.VANUME AND vp.VPCODP = l3.L3CODI AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT '11' AS codigo_empresa, l3.L3CODI AS codigo_produto,
       l3.L3NLII AS codigo_lote_interno, l1.L1NLTF AS codigo_lote_fabricante,
       l1.L1DTVL_A AS ano_validade, l1.L1DTVL_M AS mes_validade, l1.L1DTVL_D AS dia_validade,
       cl.CLCMFI AS codigo_ibge, va.VANUME AS numero_vale, l3.L3QTES AS quantidade
FROM SYSADM.VETEL311 l3
JOIN SYSADM.VETEVA11 va ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL10 cl ON cl.CLCODI = va.VACODC AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL111 l1 ON l1.L1CDPR = l3.L3CODI AND l1.L1NLTI = l3.L3NLII
WHERE va.VATIPO = 'VP' AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2 AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP11 vp
      WHERE vp.VPNUME = va.VANUME AND vp.VPCODP = l3.L3CODI AND vp.VPQTSE <> 0
  )

UNION ALL

SELECT '13' AS codigo_empresa, l3.L3CODI AS codigo_produto,
       l3.L3NLII AS codigo_lote_interno, l1.L1NLTF AS codigo_lote_fabricante,
       l1.L1DTVL_A AS ano_validade, l1.L1DTVL_M AS mes_validade, l1.L1DTVL_D AS dia_validade,
       cl.CLCMFI AS codigo_ibge, va.VANUME AS numero_vale, l3.L3QTES AS quantidade
FROM SYSADM.VETEL313 l3
JOIN SYSADM.VETEVA13 va ON va.VANUME = l3.L3NRDC
LEFT JOIN SYSADM.VETECL01 cl ON cl.CLCODI = va.VACODC AND cl.CLRAMO = va.VARACL
LEFT JOIN SYSADM.VETEL113 l1 ON l1.L1CDPR = l3.L3CODI AND l1.L1NLTI = l3.L3NLII
WHERE va.VATIPO = 'VP' AND va.VASITU IN (22, 25)
  AND l3.L3TPOR = 2 AND l3.L3QTES <> 0
  AND EXISTS (
      SELECT 1
      FROM SYSADM.VETEVP13 vp
      WHERE vp.VPNUME = va.VANUME AND vp.VPCODP = l3.L3CODI AND vp.VPQTSE <> 0
  );
