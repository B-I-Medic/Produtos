SELECT '02' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL102
WHERE L1QTES <> 0

UNION ALL

SELECT '03' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL103
WHERE L1QTES <> 0

UNION ALL

SELECT '04' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL104
WHERE L1QTES <> 0

UNION ALL

SELECT '06' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL106
WHERE L1QTES <> 0

UNION ALL

SELECT '07' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL107
WHERE L1QTES <> 0

UNION ALL

SELECT '08' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL108
WHERE L1QTES <> 0

UNION ALL

SELECT '09' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL109
WHERE L1QTES <> 0

UNION ALL

SELECT '10' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL110
WHERE L1QTES <> 0

UNION ALL

SELECT '11' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL111
WHERE L1QTES <> 0

UNION ALL

SELECT '12' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL112
WHERE L1QTES <> 0;
