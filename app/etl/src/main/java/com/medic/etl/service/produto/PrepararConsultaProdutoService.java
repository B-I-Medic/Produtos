package com.medic.etl.service.produto;

import com.medic.etl.dto.consulta.ProdutoConsultaDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PrepararConsultaProdutoService {

    private static final List<String> CODIGOS_EMPRESA_UFX_PR01 = List.of("01", "03", "04", "05", "06", "13");

    private static final String CONSULTA_UFX = """
            SELECT
                'UFX' AS Viman,
                trim('%s') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm,
                PU.PUVRCM AS CustoMedio
            FROM SYSADM.VETEPU AS PU
            JOIN SYSADM.VETEPR01 AS PR
              ON PR.PRCDPR = PU.PUCDPR
            JOIN SYSADM.VETEMA01 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU01 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP01 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO01 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE PU.PUCDUS = %d
                AND T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')

            UNION ALL

            SELECT
                'UFX' AS Viman,
                trim('07') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR07 AS PR
            JOIN SYSADM.VETEMA07 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU07 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP07 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO07 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')

            UNION ALL

            SELECT
                'UFX' AS Viman,
                trim('08') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR08 AS PR
            JOIN SYSADM.VETEMA08 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU08 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP08 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO08 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')

            UNION ALL

            SELECT
                'UFX' AS Viman,
                trim('11') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR10 AS PR
            JOIN SYSADM.VETEMA10 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU10 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP10 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO10 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')
            """;

    private static final String CONSULTA_S00 = """
            SELECT
                'S00' AS Viman,
                trim('01') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR01 AS PR
            JOIN SYSADM.VETEMA01 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU01 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP01 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO01 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')

            UNION ALL

            SELECT
                'S00' AS Viman,
                trim('02') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR02 AS PR
            JOIN SYSADM.VETEMA02 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU01 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP02 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO02 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')

            UNION ALL

            SELECT
                'S00' AS Viman,
                trim('03') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR03 AS PR
            JOIN SYSADM.VETEMA03 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU01 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP03 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO03 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')

            UNION ALL

            SELECT
                'S00' AS Viman,
                trim('04') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR04 AS PR
            JOIN SYSADM.VETEMA04 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU01 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP04 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO04 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')

            UNION ALL

            SELECT
                'S00' AS Viman,
                trim('06') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR06 AS PR
            JOIN SYSADM.VETEMA06 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU01 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP06 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO06 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')

            UNION ALL

            SELECT
                'S00' AS Viman,
                trim('07') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR07 AS PR
            JOIN SYSADM.VETEMA07 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU01 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP07 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO07 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')

            UNION ALL

            SELECT
                'S00' AS Viman,
                trim('08') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR08 AS PR
            JOIN SYSADM.VETEMA08 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU01 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP08 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO08 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')

            UNION ALL

            SELECT
                'S00' AS Viman,
                trim('09') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR09 AS PR
            JOIN SYSADM.VETEMA09 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU01 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP09 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO09 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')

            UNION ALL

            SELECT
                'S00' AS Viman,
                trim('10') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR10 AS PR
            JOIN SYSADM.VETEMA10 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU01 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP10 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO10 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')

            UNION ALL

            SELECT
                'S00' AS Viman,
                trim('11') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR11 AS PR
            JOIN SYSADM.VETEMA11 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU01 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP11 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO11 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')

            UNION ALL

            SELECT
                'S00' AS Viman,
                trim('12') AS CodEmpresa,
                TRIM(PR.PRCDPR) AS CodProduto,
                TRIM(PR.PRNOME) AS Descricao,
                TRIM(MA.MADESC) AS Marca,
                CASE
                    WHEN PR.PRTPRM = 1 THEN 'Implantes/Descartaveis'
                    WHEN PR.PRTPRM = 2 THEN 'Instrumental/Equipamento'
                    WHEN PR.PRTPRM = 3 THEN 'Imobilizado'
                    ELSE 'Tipo não identificado'
                    END AS Tipo,
                TRIM(PR.PRNRRG) AS Anvisa,
                CASE
                    WHEN PR.PRSITU = 'A' THEN 'Ativo em catálogo'
                    WHEN PR.PRSITU = 'B' THEN 'Ponta de estoque em catálogo'
                    WHEN PR.PRSITU = 'C' THEN 'Fora de linha em catálogo'
                    WHEN PR.PRSITU = 'F' THEN 'Ativo descontinuado'
                    WHEN PR.PRSITU = 'G' THEN 'Ponta de estoque descontinuado'
                    WHEN PR.PRSITU = 'H' THEN 'Fora de linha descontinuado'
                    ELSE 'Situação não identificada'
                END AS Situacao,
                CASE
                    WHEN FU.FUNOME IS NULL THEN 'Não identificado'
                    ELSE TRIM(FU.FUNOME)
                END AS CriadoPor,
                CASE
                    WHEN PR.PRDTCD = 0 THEN NULL
                    ELSE SUBSTRING(cast(PR.PRDTCD as char(8)), 1, 4) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 5, 2) || '-' ||
                        SUBSTRING(cast(PR.PRDTCD as char(8)), 7, 2) || ' 00:00:00'
                END AS CriadoEm
            FROM SYSADM.VETEPR12 AS PR
            JOIN SYSADM.VETEMA12 AS MA
              ON MA.MACODI = PR.PRCDMA
            LEFT JOIN SYSADM.VETEFU01 AS FU
              ON FU.FUCODI = PR.PRFUNC
            JOIN SYSADM.VETETP12 AS TP
              ON PR.PRTPPR = TP.TPCODI
            JOIN SYSADM.VETETO12 AS T
              ON T.TOCODI = TP.TPCDTO
            WHERE T.TODESC IN ('DESCARTAVEL', 'ESTERIL', 'IMPLANTE')
            """;

    public ProdutoConsultaDTO montarConsultas() {
        return new ProdutoConsultaDTO(montarConsultaUfx(), adicionarCustoMedio(CONSULTA_S00, "PR.PRVRCM"));
    }

    private String montarConsultaUfx() {

        String[] ramosUfx = CONSULTA_UFX.split("UNION ALL");
        String consultaBasePr01 = ramosUfx[0];
        List<String> consultas = new ArrayList<>();

        for (String codigoEmpresa : CODIGOS_EMPRESA_UFX_PR01) {
            consultas.add(montarConsultaEmpresaUfxPr01(consultaBasePr01, codigoEmpresa));
        }

        for (int i = 1; i < ramosUfx.length; i++) {
            consultas.add(adicionarCustoMedio(ramosUfx[i], "PR.PRVRCM"));
        }

        return String.join("\nUNION ALL\n", consultas);
    }

    private String montarConsultaEmpresaUfxPr01(String consultaBasePr01, String codigoEmpresa) {

        return consultaBasePr01.formatted(codigoEmpresa, Integer.parseInt(codigoEmpresa));
    }

    private String adicionarCustoMedio(String consulta, String colunaCustoMedio) {

        return consulta.replace(
                "END AS CriadoEm",
                "END AS CriadoEm,\n                " + colunaCustoMedio + " AS CustoMedio"
        );
    }
}
