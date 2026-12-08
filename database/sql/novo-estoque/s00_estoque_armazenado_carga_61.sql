SELECT '62' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL162
WHERE L1QTES <> 0

UNION ALL

SELECT '63' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL163
WHERE L1QTES <> 0

UNION ALL

SELECT '64' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL164
WHERE L1QTES <> 0

UNION ALL

SELECT '66' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL166
WHERE L1QTES <> 0

UNION ALL

SELECT '67' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL167
WHERE L1QTES <> 0

UNION ALL

SELECT '68' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL168
WHERE L1QTES <> 0

UNION ALL

SELECT '69' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL169
WHERE L1QTES <> 0

UNION ALL

SELECT '70' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL170
WHERE L1QTES <> 0

UNION ALL

SELECT '71' AS codigo_empresa, L1CDPR AS codigo_produto,
       L1NLTI AS codigo_lote_interno, L1NLTF AS codigo_lote_fabricante,
       L1DTVL_A AS ano_validade, L1DTVL_M AS mes_validade, L1DTVL_D AS dia_validade,
       L1QTES AS quantidade
FROM SYSADM.VETEL171
WHERE L1QTES <> 0;
