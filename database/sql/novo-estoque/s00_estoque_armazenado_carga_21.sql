SELECT '22' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL122
WHERE L1QTES <> 0

UNION ALL

SELECT '23' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL123
WHERE L1QTES <> 0

UNION ALL

SELECT '24' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL124
WHERE L1QTES <> 0

UNION ALL

SELECT '26' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL126
WHERE L1QTES <> 0

UNION ALL

SELECT '27' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL127
WHERE L1QTES <> 0

UNION ALL

SELECT '28' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL128
WHERE L1QTES <> 0

UNION ALL

SELECT '29' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL129
WHERE L1QTES <> 0

UNION ALL

SELECT '30' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL130
WHERE L1QTES <> 0

UNION ALL

SELECT '31' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL131
WHERE L1QTES <> 0

UNION ALL

SELECT '32' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL132
WHERE L1QTES <> 0;
