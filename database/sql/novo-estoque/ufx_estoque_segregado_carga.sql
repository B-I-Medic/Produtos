SELECT '01' AS codigo_empresa, es.ESCDPR AS codigo_produto,
       es.ESNLTI AS codigo_lote_interno, l.L1NLTF AS codigo_lote_fabricante,
       l.L1DTVL_A AS ano_validade, l.L1DTVL_M AS mes_validade, l.L1DTVL_D AS dia_validade,
       es.ESCDNC AS codigo_local_segregado, es.ESQTDE AS quantidade
FROM SYSADM.VETEES01 es
LEFT JOIN SYSADM.VETEL101 l ON l.L1CDPR = es.ESCDPR AND l.L1NLTI = es.ESNLTI
WHERE es.ESQTDE <> 0

UNION ALL

SELECT '03' AS codigo_empresa, es.ESCDPR AS codigo_produto,
       es.ESNLTI AS codigo_lote_interno, l.L1NLTF AS codigo_lote_fabricante,
       l.L1DTVL_A AS ano_validade, l.L1DTVL_M AS mes_validade, l.L1DTVL_D AS dia_validade,
       es.ESCDNC AS codigo_local_segregado, es.ESQTDE AS quantidade
FROM SYSADM.VETEES03 es
LEFT JOIN SYSADM.VETEL103 l ON l.L1CDPR = es.ESCDPR AND l.L1NLTI = es.ESNLTI
WHERE es.ESQTDE <> 0

UNION ALL

SELECT '04' AS codigo_empresa, es.ESCDPR AS codigo_produto,
       es.ESNLTI AS codigo_lote_interno, l.L1NLTF AS codigo_lote_fabricante,
       l.L1DTVL_A AS ano_validade, l.L1DTVL_M AS mes_validade, l.L1DTVL_D AS dia_validade,
       es.ESCDNC AS codigo_local_segregado, es.ESQTDE AS quantidade
FROM SYSADM.VETEES04 es
LEFT JOIN SYSADM.VETEL104 l ON l.L1CDPR = es.ESCDPR AND l.L1NLTI = es.ESNLTI
WHERE es.ESQTDE <> 0

UNION ALL

SELECT '05' AS codigo_empresa, es.ESCDPR AS codigo_produto,
       es.ESNLTI AS codigo_lote_interno, l.L1NLTF AS codigo_lote_fabricante,
       l.L1DTVL_A AS ano_validade, l.L1DTVL_M AS mes_validade, l.L1DTVL_D AS dia_validade,
       es.ESCDNC AS codigo_local_segregado, es.ESQTDE AS quantidade
FROM SYSADM.VETEES05 es
LEFT JOIN SYSADM.VETEL105 l ON l.L1CDPR = es.ESCDPR AND l.L1NLTI = es.ESNLTI
WHERE es.ESQTDE <> 0

UNION ALL

SELECT '06' AS codigo_empresa, es.ESCDPR AS codigo_produto,
       es.ESNLTI AS codigo_lote_interno, l.L1NLTF AS codigo_lote_fabricante,
       l.L1DTVL_A AS ano_validade, l.L1DTVL_M AS mes_validade, l.L1DTVL_D AS dia_validade,
       es.ESCDNC AS codigo_local_segregado, es.ESQTDE AS quantidade
FROM SYSADM.VETEES06 es
LEFT JOIN SYSADM.VETEL106 l ON l.L1CDPR = es.ESCDPR AND l.L1NLTI = es.ESNLTI
WHERE es.ESQTDE <> 0

UNION ALL

SELECT '07' AS codigo_empresa, es.ESCDPR AS codigo_produto,
       es.ESNLTI AS codigo_lote_interno, l.L1NLTF AS codigo_lote_fabricante,
       l.L1DTVL_A AS ano_validade, l.L1DTVL_M AS mes_validade, l.L1DTVL_D AS dia_validade,
       es.ESCDNC AS codigo_local_segregado, es.ESQTDE AS quantidade
FROM SYSADM.VETEES07 es
LEFT JOIN SYSADM.VETEL107 l ON l.L1CDPR = es.ESCDPR AND l.L1NLTI = es.ESNLTI
WHERE es.ESQTDE <> 0

UNION ALL

SELECT '08' AS codigo_empresa, es.ESCDPR AS codigo_produto,
       es.ESNLTI AS codigo_lote_interno, l.L1NLTF AS codigo_lote_fabricante,
       l.L1DTVL_A AS ano_validade, l.L1DTVL_M AS mes_validade, l.L1DTVL_D AS dia_validade,
       es.ESCDNC AS codigo_local_segregado, es.ESQTDE AS quantidade
FROM SYSADM.VETEES08 es
LEFT JOIN SYSADM.VETEL108 l ON l.L1CDPR = es.ESCDPR AND l.L1NLTI = es.ESNLTI
WHERE es.ESQTDE <> 0

UNION ALL

SELECT '11' AS codigo_empresa, es.ESCDPR AS codigo_produto,
       es.ESNLTI AS codigo_lote_interno, l.L1NLTF AS codigo_lote_fabricante,
       l.L1DTVL_A AS ano_validade, l.L1DTVL_M AS mes_validade, l.L1DTVL_D AS dia_validade,
       es.ESCDNC AS codigo_local_segregado, es.ESQTDE AS quantidade
FROM SYSADM.VETEES11 es
LEFT JOIN SYSADM.VETEL111 l ON l.L1CDPR = es.ESCDPR AND l.L1NLTI = es.ESNLTI
WHERE es.ESQTDE <> 0

UNION ALL

SELECT '13' AS codigo_empresa, es.ESCDPR AS codigo_produto,
       es.ESNLTI AS codigo_lote_interno, l.L1NLTF AS codigo_lote_fabricante,
       l.L1DTVL_A AS ano_validade, l.L1DTVL_M AS mes_validade, l.L1DTVL_D AS dia_validade,
       es.ESCDNC AS codigo_local_segregado, es.ESQTDE AS quantidade
FROM SYSADM.VETEES13 es
LEFT JOIN SYSADM.VETEL113 l ON l.L1CDPR = es.ESCDPR AND l.L1NLTI = es.ESNLTI
WHERE es.ESQTDE <> 0;
