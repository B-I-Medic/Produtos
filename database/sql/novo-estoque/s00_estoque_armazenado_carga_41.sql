SELECT '42' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL142
WHERE L1QTES <> 0

UNION ALL

SELECT '43' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL143
WHERE L1QTES <> 0

UNION ALL

SELECT '44' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL144
WHERE L1QTES <> 0

UNION ALL

SELECT '46' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL146
WHERE L1QTES <> 0

UNION ALL

SELECT '47' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL147
WHERE L1QTES <> 0

UNION ALL

SELECT '48' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL148
WHERE L1QTES <> 0

UNION ALL

SELECT '49' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL149
WHERE L1QTES <> 0

UNION ALL

SELECT '50' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL150
WHERE L1QTES <> 0

UNION ALL

SELECT '51' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL151
WHERE L1QTES <> 0

UNION ALL

SELECT '52' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL152
WHERE L1QTES <> 0;
