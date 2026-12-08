SELECT
    '01' AS codigo_empresa,
    TRIM(origem.produto) AS codigo_produto,
    cl.CLCMFI AS codigo_ibge,
    origem.data_aprovada,
    SUM(origem.consumo_bloco_1) AS consumo_bloco_1,
    SUM(origem.consumo_bloco_2) AS consumo_bloco_2,
    SUM(origem.consumo_bloco_3) AS consumo_bloco_3,
    SUM(origem.quantidade_orcamentos_aprovados) AS quantidade_orcamentos_aprovados
FROM (
    SELECT
        p.VPCODP AS produto,
        v.VACLFT AS cliente_ibge,
        CAST(NULL AS INTEGER) AS data_aprovada,
        SUM(CASE WHEN v.VADTPV < {{INICIO_BLOCO_2}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_1,
        SUM(CASE WHEN v.VADTPV >= {{INICIO_BLOCO_2}} AND v.VADTPV < {{INICIO_BLOCO_3}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_2,
        SUM(CASE WHEN v.VADTPV >= {{INICIO_BLOCO_3}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_3,
        0 AS quantidade_orcamentos_aprovados
    FROM SYSADM.VETEVA01 v
    JOIN SYSADM.VETEVP01 p ON p.VPNUME = v.VANUME
    WHERE v.VADTPV >= {{INICIO_HISTORICO}}
      AND v.VADTPV < {{DATA_REFERENCIA}}
      AND v.VASITU IN (50, 60, 70, 71)
      AND v.VATIPO IN ('VD', 'VU')
      AND p.VPQTUT <> 0
    GROUP BY p.VPCODP, v.VACLFT
    UNION ALL
    SELECT
        i.IVCODP AS produto,
        o.PVCDHO AS cliente_ibge,
        o.PVDTCI AS data_aprovada,
        0 AS consumo_bloco_1,
        0 AS consumo_bloco_2,
        0 AS consumo_bloco_3,
        SUM(i.IVQTDE) AS quantidade_orcamentos_aprovados
    FROM SYSADM.VETEPV01 o
    JOIN SYSADM.VETEIV01 i ON i.IVNRPD = o.PVNRPD
    WHERE o.PVORVA = 2
      AND o.PVDTCI >= {{DATA_REFERENCIA}}
      AND o.PVDTCI < {{FIM_HORIZONTE_EXCLUSIVO}}
    GROUP BY i.IVCODP, o.PVCDHO, o.PVDTCI
) origem
LEFT JOIN SYSADM.VETECL01 cl ON cl.CLCODI = origem.cliente_ibge
    AND cl.CLRAMO = 1
GROUP BY TRIM(origem.produto), cl.CLCMFI, origem.data_aprovada

UNION ALL

SELECT
    '03' AS codigo_empresa,
    TRIM(origem.produto) AS codigo_produto,
    cl.CLCMFI AS codigo_ibge,
    origem.data_aprovada,
    SUM(origem.consumo_bloco_1) AS consumo_bloco_1,
    SUM(origem.consumo_bloco_2) AS consumo_bloco_2,
    SUM(origem.consumo_bloco_3) AS consumo_bloco_3,
    SUM(origem.quantidade_orcamentos_aprovados) AS quantidade_orcamentos_aprovados
FROM (
    SELECT
        p.VPCODP AS produto,
        v.VACLFT AS cliente_ibge,
        CAST(NULL AS INTEGER) AS data_aprovada,
        SUM(CASE WHEN v.VADTPV < {{INICIO_BLOCO_2}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_1,
        SUM(CASE WHEN v.VADTPV >= {{INICIO_BLOCO_2}} AND v.VADTPV < {{INICIO_BLOCO_3}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_2,
        SUM(CASE WHEN v.VADTPV >= {{INICIO_BLOCO_3}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_3,
        0 AS quantidade_orcamentos_aprovados
    FROM SYSADM.VETEVA03 v
    JOIN SYSADM.VETEVP03 p ON p.VPNUME = v.VANUME
    WHERE v.VADTPV >= {{INICIO_HISTORICO}}
      AND v.VADTPV < {{DATA_REFERENCIA}}
      AND v.VASITU IN (50, 60, 70, 71)
      AND v.VATIPO IN ('VD', 'VU')
      AND p.VPQTUT <> 0
    GROUP BY p.VPCODP, v.VACLFT
    UNION ALL
    SELECT
        i.IVCODP AS produto,
        o.PVCDHO AS cliente_ibge,
        o.PVDTCI AS data_aprovada,
        0 AS consumo_bloco_1,
        0 AS consumo_bloco_2,
        0 AS consumo_bloco_3,
        SUM(i.IVQTDE) AS quantidade_orcamentos_aprovados
    FROM SYSADM.VETEPV03 o
    JOIN SYSADM.VETEIV03 i ON i.IVNRPD = o.PVNRPD
    WHERE o.PVORVA = 2
      AND o.PVDTCI >= {{DATA_REFERENCIA}}
      AND o.PVDTCI < {{FIM_HORIZONTE_EXCLUSIVO}}
    GROUP BY i.IVCODP, o.PVCDHO, o.PVDTCI
) origem
LEFT JOIN SYSADM.VETECL01 cl ON cl.CLCODI = origem.cliente_ibge
    AND cl.CLRAMO = 1
GROUP BY TRIM(origem.produto), cl.CLCMFI, origem.data_aprovada

UNION ALL

SELECT
    '04' AS codigo_empresa,
    TRIM(origem.produto) AS codigo_produto,
    cl.CLCMFI AS codigo_ibge,
    origem.data_aprovada,
    SUM(origem.consumo_bloco_1) AS consumo_bloco_1,
    SUM(origem.consumo_bloco_2) AS consumo_bloco_2,
    SUM(origem.consumo_bloco_3) AS consumo_bloco_3,
    SUM(origem.quantidade_orcamentos_aprovados) AS quantidade_orcamentos_aprovados
FROM (
    SELECT
        p.VPCODP AS produto,
        v.VACLFT AS cliente_ibge,
        CAST(NULL AS INTEGER) AS data_aprovada,
        SUM(CASE WHEN v.VADTPV < {{INICIO_BLOCO_2}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_1,
        SUM(CASE WHEN v.VADTPV >= {{INICIO_BLOCO_2}} AND v.VADTPV < {{INICIO_BLOCO_3}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_2,
        SUM(CASE WHEN v.VADTPV >= {{INICIO_BLOCO_3}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_3,
        0 AS quantidade_orcamentos_aprovados
    FROM SYSADM.VETEVA04 v
    JOIN SYSADM.VETEVP04 p ON p.VPNUME = v.VANUME
    WHERE v.VADTPV >= {{INICIO_HISTORICO}}
      AND v.VADTPV < {{DATA_REFERENCIA}}
      AND v.VASITU IN (50, 60, 70, 71)
      AND v.VATIPO IN ('VD', 'VU')
      AND p.VPQTUT <> 0
    GROUP BY p.VPCODP, v.VACLFT
    UNION ALL
    SELECT
        i.IVCODP AS produto,
        o.PVCDHO AS cliente_ibge,
        o.PVDTCI AS data_aprovada,
        0 AS consumo_bloco_1,
        0 AS consumo_bloco_2,
        0 AS consumo_bloco_3,
        SUM(i.IVQTDE) AS quantidade_orcamentos_aprovados
    FROM SYSADM.VETEPV04 o
    JOIN SYSADM.VETEIV04 i ON i.IVNRPD = o.PVNRPD
    WHERE o.PVORVA = 2
      AND o.PVDTCI >= {{DATA_REFERENCIA}}
      AND o.PVDTCI < {{FIM_HORIZONTE_EXCLUSIVO}}
    GROUP BY i.IVCODP, o.PVCDHO, o.PVDTCI
) origem
LEFT JOIN SYSADM.VETECL01 cl ON cl.CLCODI = origem.cliente_ibge
    AND cl.CLRAMO = 1
GROUP BY TRIM(origem.produto), cl.CLCMFI, origem.data_aprovada

UNION ALL

SELECT
    '05' AS codigo_empresa,
    TRIM(origem.produto) AS codigo_produto,
    cl.CLCMFI AS codigo_ibge,
    origem.data_aprovada,
    SUM(origem.consumo_bloco_1) AS consumo_bloco_1,
    SUM(origem.consumo_bloco_2) AS consumo_bloco_2,
    SUM(origem.consumo_bloco_3) AS consumo_bloco_3,
    SUM(origem.quantidade_orcamentos_aprovados) AS quantidade_orcamentos_aprovados
FROM (
    SELECT
        p.VPCODP AS produto,
        v.VACLFT AS cliente_ibge,
        CAST(NULL AS INTEGER) AS data_aprovada,
        SUM(CASE WHEN v.VADTPV < {{INICIO_BLOCO_2}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_1,
        SUM(CASE WHEN v.VADTPV >= {{INICIO_BLOCO_2}} AND v.VADTPV < {{INICIO_BLOCO_3}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_2,
        SUM(CASE WHEN v.VADTPV >= {{INICIO_BLOCO_3}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_3,
        0 AS quantidade_orcamentos_aprovados
    FROM SYSADM.VETEVA05 v
    JOIN SYSADM.VETEVP05 p ON p.VPNUME = v.VANUME
    WHERE v.VADTPV >= {{INICIO_HISTORICO}}
      AND v.VADTPV < {{DATA_REFERENCIA}}
      AND v.VASITU IN (50, 60, 70, 71)
      AND v.VATIPO IN ('VD', 'VU')
      AND p.VPQTUT <> 0
    GROUP BY p.VPCODP, v.VACLFT
    UNION ALL
    SELECT
        i.IVCODP AS produto,
        o.PVCDHO AS cliente_ibge,
        o.PVDTCI AS data_aprovada,
        0 AS consumo_bloco_1,
        0 AS consumo_bloco_2,
        0 AS consumo_bloco_3,
        SUM(i.IVQTDE) AS quantidade_orcamentos_aprovados
    FROM SYSADM.VETEPV05 o
    JOIN SYSADM.VETEIV05 i ON i.IVNRPD = o.PVNRPD
    WHERE o.PVORVA = 2
      AND o.PVDTCI >= {{DATA_REFERENCIA}}
      AND o.PVDTCI < {{FIM_HORIZONTE_EXCLUSIVO}}
    GROUP BY i.IVCODP, o.PVCDHO, o.PVDTCI
) origem
LEFT JOIN SYSADM.VETECL01 cl ON cl.CLCODI = origem.cliente_ibge
    AND cl.CLRAMO = 1
GROUP BY TRIM(origem.produto), cl.CLCMFI, origem.data_aprovada

UNION ALL

SELECT
    '06' AS codigo_empresa,
    TRIM(origem.produto) AS codigo_produto,
    cl.CLCMFI AS codigo_ibge,
    origem.data_aprovada,
    SUM(origem.consumo_bloco_1) AS consumo_bloco_1,
    SUM(origem.consumo_bloco_2) AS consumo_bloco_2,
    SUM(origem.consumo_bloco_3) AS consumo_bloco_3,
    SUM(origem.quantidade_orcamentos_aprovados) AS quantidade_orcamentos_aprovados
FROM (
    SELECT
        p.VPCODP AS produto,
        v.VACLFT AS cliente_ibge,
        CAST(NULL AS INTEGER) AS data_aprovada,
        SUM(CASE WHEN v.VADTPV < {{INICIO_BLOCO_2}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_1,
        SUM(CASE WHEN v.VADTPV >= {{INICIO_BLOCO_2}} AND v.VADTPV < {{INICIO_BLOCO_3}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_2,
        SUM(CASE WHEN v.VADTPV >= {{INICIO_BLOCO_3}} THEN p.VPQTUT ELSE 0 END) AS consumo_bloco_3,
        0 AS quantidade_orcamentos_aprovados
    FROM SYSADM.VETEVA06 v
    JOIN SYSADM.VETEVP06 p ON p.VPNUME = v.VANUME
    WHERE v.VADTPV >= {{INICIO_HISTORICO}}
      AND v.VADTPV < {{DATA_REFERENCIA}}
      AND v.VASITU IN (50, 60, 70, 71)
      AND v.VATIPO IN ('VD', 'VU')
      AND p.VPQTUT <> 0
    GROUP BY p.VPCODP, v.VACLFT
    UNION ALL
    SELECT
        i.IVCODP AS produto,
        o.PVCDHO AS cliente_ibge,
        o.PVDTCI AS data_aprovada,
        0 AS consumo_bloco_1,
        0 AS consumo_bloco_2,
        0 AS consumo_bloco_3,
        SUM(i.IVQTDE) AS quantidade_orcamentos_aprovados
    FROM SYSADM.VETEPV06 o
    JOIN SYSADM.VETEIV06 i ON i.IVNRPD = o.PVNRPD
    WHERE o.PVORVA = 2
      AND o.PVDTCI >= {{DATA_REFERENCIA}}
      AND o.PVDTCI < {{FIM_HORIZONTE_EXCLUSIVO}}
    GROUP BY i.IVCODP, o.PVCDHO, o.PVDTCI
) origem
LEFT JOIN SYSADM.VETECL01 cl ON cl.CLCODI = origem.cliente_ibge
    AND cl.CLRAMO = 1
GROUP BY TRIM(origem.produto), cl.CLCMFI, origem.data_aprovada;
