-- Estoque interno da Surgilog. A unidade 99 possui apenas estoque proprio.
SELECT

    1 AS codigo_unidade_surgilog,

    1 AS codigo_empresa,

    3550308 AS codigo_ibge,

    l.L1CDPR AS codigo_produto,

    t.TODESC AS topico_produto,

    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,

    CASE

        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999

         AND l.L1DTVL_M BETWEEN 1 AND 12

         AND l.L1DTVL_D BETWEEN 1 AND 31

        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'

          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END

          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'

          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END

          || CAST(l.L1DTVL_D AS VARCHAR(2))

        ELSE NULL

    END AS data_validade,

    l.L1QTES AS quantidade_disponivel,

    p.PRUNID AS unidade_medida,

    c.PUVRCM AS custo_medio_unitario

FROM SYSADM.VETEL101 l

LEFT JOIN SYSADM.VETEPR01 p

  ON p.PRCDPR = l.L1CDPR

LEFT JOIN SYSADM.VETETP01 tp

  ON tp.TPCODI = p.PRTPPR

LEFT JOIN SYSADM.VETETO01 t

  ON t.TOCODI = tp.TPCDTO

LEFT JOIN SYSADM.VETEPU c

  ON c.PUCDUS = 1

 AND c.PUCDPR = l.L1CDPR

WHERE l.L1QTES <> 0

UNION ALL

SELECT

    21 AS codigo_unidade_surgilog,

    21 AS codigo_empresa,

    5103403 AS codigo_ibge,

    l.L1CDPR AS codigo_produto,

    t.TODESC AS topico_produto,

    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,

    CASE

        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999

         AND l.L1DTVL_M BETWEEN 1 AND 12

         AND l.L1DTVL_D BETWEEN 1 AND 31

        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'

          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END

          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'

          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END

          || CAST(l.L1DTVL_D AS VARCHAR(2))

        ELSE NULL

    END AS data_validade,

    l.L1QTES AS quantidade_disponivel,

    p.PRUNID AS unidade_medida,

    c.PUVRCM AS custo_medio_unitario

FROM SYSADM.VETEL121 l

LEFT JOIN SYSADM.VETEPR01 p

  ON p.PRCDPR = l.L1CDPR

LEFT JOIN SYSADM.VETETP01 tp

  ON tp.TPCODI = p.PRTPPR

LEFT JOIN SYSADM.VETETO01 t

  ON t.TOCODI = tp.TPCDTO

LEFT JOIN SYSADM.VETEPU c

  ON c.PUCDUS = 21

 AND c.PUCDPR = l.L1CDPR

WHERE l.L1QTES <> 0

UNION ALL

SELECT

    41 AS codigo_unidade_surgilog,

    41 AS codigo_empresa,

    5300108 AS codigo_ibge,

    l.L1CDPR AS codigo_produto,

    t.TODESC AS topico_produto,

    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,

    CASE

        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999

         AND l.L1DTVL_M BETWEEN 1 AND 12

         AND l.L1DTVL_D BETWEEN 1 AND 31

        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'

          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END

          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'

          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END

          || CAST(l.L1DTVL_D AS VARCHAR(2))

        ELSE NULL

    END AS data_validade,

    l.L1QTES AS quantidade_disponivel,

    p.PRUNID AS unidade_medida,

    c.PUVRCM AS custo_medio_unitario

FROM SYSADM.VETEL141 l

LEFT JOIN SYSADM.VETEPR01 p

  ON p.PRCDPR = l.L1CDPR

LEFT JOIN SYSADM.VETETP01 tp

  ON tp.TPCODI = p.PRTPPR

LEFT JOIN SYSADM.VETETO01 t

  ON t.TOCODI = tp.TPCDTO

LEFT JOIN SYSADM.VETEPU c

  ON c.PUCDUS = 41

 AND c.PUCDPR = l.L1CDPR

WHERE l.L1QTES <> 0

UNION ALL

SELECT

    61 AS codigo_unidade_surgilog,

    61 AS codigo_empresa,

    2927408 AS codigo_ibge,

    l.L1CDPR AS codigo_produto,

    t.TODESC AS topico_produto,

    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,

    CASE

        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999

         AND l.L1DTVL_M BETWEEN 1 AND 12

         AND l.L1DTVL_D BETWEEN 1 AND 31

        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'

          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END

          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'

          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END

          || CAST(l.L1DTVL_D AS VARCHAR(2))

        ELSE NULL

    END AS data_validade,

    l.L1QTES AS quantidade_disponivel,

    p.PRUNID AS unidade_medida,

    c.PUVRCM AS custo_medio_unitario

FROM SYSADM.VETEL161 l

LEFT JOIN SYSADM.VETEPR01 p

  ON p.PRCDPR = l.L1CDPR

LEFT JOIN SYSADM.VETETP01 tp

  ON tp.TPCODI = p.PRTPPR

LEFT JOIN SYSADM.VETETO01 t

  ON t.TOCODI = tp.TPCDTO

LEFT JOIN SYSADM.VETEPU c

  ON c.PUCDUS = 61

 AND c.PUCDPR = l.L1CDPR

WHERE l.L1QTES <> 0

UNION ALL

SELECT

    99 AS codigo_unidade_surgilog,

    99 AS codigo_empresa,

    3543402 AS codigo_ibge,

    l.L1CDPR AS codigo_produto,

    t.TODESC AS topico_produto,

    l.L1NLTI AS codigo_lote_interno,
    l.L1NLTF AS codigo_lote,

    CASE

        WHEN l.L1DTVL_A BETWEEN 1000 AND 9999

         AND l.L1DTVL_M BETWEEN 1 AND 12

         AND l.L1DTVL_D BETWEEN 1 AND 31

        THEN CAST(l.L1DTVL_A AS VARCHAR(4)) || '-'

          || CASE WHEN l.L1DTVL_M < 10 THEN '0' ELSE '' END

          || CAST(l.L1DTVL_M AS VARCHAR(2)) || '-'

          || CASE WHEN l.L1DTVL_D < 10 THEN '0' ELSE '' END

          || CAST(l.L1DTVL_D AS VARCHAR(2))

        ELSE NULL

    END AS data_validade,

    l.L1QTES AS quantidade_disponivel,

    p.PRUNID AS unidade_medida,

    c.PUVRCM AS custo_medio_unitario

FROM SYSADM.VETEL199 l

LEFT JOIN SYSADM.VETEPR01 p

  ON p.PRCDPR = l.L1CDPR

LEFT JOIN SYSADM.VETETP01 tp

  ON tp.TPCODI = p.PRTPPR

LEFT JOIN SYSADM.VETETO01 t

  ON t.TOCODI = tp.TPCDTO

LEFT JOIN SYSADM.VETEPU c

  ON c.PUCDUS = 99

 AND c.PUCDPR = l.L1CDPR

WHERE l.L1QTES <> 0;
