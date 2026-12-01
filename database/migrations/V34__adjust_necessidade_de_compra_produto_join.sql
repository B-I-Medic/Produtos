CREATE OR REPLACE VIEW necessidade_de_compra AS
WITH ultimo_processamento_demanda AS (
    SELECT p.id
    FROM processamento p
    WHERE p.status = 'CONCLUIDO'
      AND p.entidade = 'DEMANDA'
    ORDER BY p.concluido_em DESC
    LIMIT 1
), demanda_tratada AS (
    SELECT
        'UFX' AS viman,
        d.cod_empresa AS cod_empresa,
        d.cod_ibge AS cod_ibge,
        d.cod_produto AS cod_produto,
        qnt_orcado * (SELECT t.taxa FROM taxa t WHERE t.descricao = 'ORCAMENTO') AS qnt_orcado_taxa,
        qnt_aprovado * (SELECT t.taxa FROM taxa t WHERE t.descricao = 'ORCAMENTO_APROVADO') AS qnt_aprovado_taxa,
        qnt_agendado * (SELECT t.taxa FROM taxa t WHERE t.descricao = 'AGENDAMENTO') AS qnt_agendado_taxa,
        qnt_utilizado * (SELECT t.taxa FROM taxa t WHERE t.descricao = 'CIRURGIA') AS qnt_utilizado_taxa,
        (qnt_orcado * (SELECT t.taxa FROM taxa t WHERE t.descricao = 'ORCAMENTO') +
         qnt_aprovado * (SELECT t.taxa FROM taxa t WHERE t.descricao = 'ORCAMENTO_APROVADO')) +
        (qnt_agendado * (SELECT t.taxa FROM taxa t WHERE t.descricao = 'AGENDAMENTO') +
         qnt_utilizado * (SELECT t.taxa FROM taxa t WHERE t.descricao = 'CIRURGIA')) AS demanda_total
    FROM demanda d
    WHERE d.processamento = (SELECT * FROM ultimo_processamento_demanda)
), estoque_demanda AS (
    SELECT
        COALESCE(mv.viman, dt.viman) AS viman,
        COALESCE(mv.cod_empresa, dt.cod_empresa) AS cod_empresa,
        COALESCE(mv.cod_ibge, dt.cod_ibge) AS cod_ibge,
        COALESCE(mv.cod_produto, dt.cod_produto) AS cod_produto,
        COALESCE(mv.estoqueinterno, 0) AS estoque_interno,
        COALESCE(mv.estoquesegregado, 0) AS estoque_segregado,
        COALESCE(mv.estoquevp, 0) AS estoque_vp,
        COALESCE(mv.estoquetotal, 0) AS estoque_total,
        COALESCE(dt.qnt_orcado_taxa, 0) AS demanda_orcado,
        COALESCE(dt.qnt_aprovado_taxa, 0) AS demanda_aprovado,
        COALESCE(dt.qnt_agendado_taxa, 0) AS demanda_agendado,
        COALESCE(dt.qnt_utilizado_taxa, 0) AS demanda_utilizado,
        COALESCE(dt.demanda_total, 0) AS demanda_total
    FROM mv_estoque mv
    FULL OUTER JOIN demanda_tratada dt
        ON mv.viman = dt.viman
       AND mv.cod_empresa = dt.cod_empresa
       AND mv.cod_ibge = dt.cod_ibge
       AND mv.cod_produto = dt.cod_produto
    WHERE mv.estoquetotal > 0 OR dt.demanda_total > 0
)
SELECT
    ed.viman AS viman,
    ed.cod_empresa AS cod_empresa,
    e.descricao AS empresa,
    m.descricao AS municipio,
    m.estado AS estado,
    cd.descricao AS centro_distribuicao,
    ed.cod_produto AS cod_produto,
    p.descricao AS produto,
    p.marca AS marca,
    COALESCE(p.anvisa, 'Sem anvisa') AS anvisa,
    ed.estoque_interno,
    ed.estoque_segregado,
    ed.estoque_vp,
    ed.estoque_total,
    ed.demanda_orcado,
    ed.demanda_aprovado,
    ed.demanda_agendado,
    ed.demanda_utilizado,
    ed.demanda_total,
    ed.estoque_total - ed.demanda_total AS necessidade_de_compra
FROM estoque_demanda ed
JOIN empresa e
    ON e.codigo_empresa = ed.cod_empresa
   AND e.viman = ed.viman
JOIN municipio m
    ON m.cod_ibge = ed.cod_ibge
JOIN centro_distribuicao cd
    ON m.id_centro_distribuicao = cd.id
JOIN produto p
    ON p.viman = ed.viman
   AND p.cod_empresa::int = ((ed.cod_empresa::int - 1) % 20) + 1
   AND p.cod_produto = ed.cod_produto;
