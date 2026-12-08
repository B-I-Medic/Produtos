SELECT '01' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL101
WHERE L1QTES <> 0

UNION ALL

SELECT '21' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL121
WHERE L1QTES <> 0

UNION ALL

SELECT '41' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL141
WHERE L1QTES <> 0

UNION ALL

SELECT '61' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL161
WHERE L1QTES <> 0

UNION ALL

SELECT '99' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL199
WHERE L1QTES <> 0;
