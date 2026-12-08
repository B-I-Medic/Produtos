CREATE VIEW novo_forecast_catalogo_segregado AS
SELECT c.id, c.id_empresa, o.fonte, o.codigo_empresa, c.cod_segregado,
       c.descricao, c.cod_ibge, c.ativo
FROM estoque_segregado_catalogo c
JOIN empresa e ON e.id = c.id_empresa AND e.possui_estoque_segregado
JOIN novo_estoque_empresa_origem o ON o.fonte = e.viman AND o.codigo_empresa = e.codigo_empresa
WHERE o.fonte = 'UFX';

CREATE OR REPLACE VIEW novo_estoque_posicao_atual AS
SELECT p.id, p.carga_id, p.fonte, c.categoria, c.referencia_em,
       p.codigo_empresa, p.codigo_produto,
       CASE WHEN c.categoria = 'SEGREGADO' THEN catalogo.cod_ibge ELSE p.cod_ibge END AS cod_ibge,
       m.descricao AS municipio,
       p.lote_id, p.codigo_local_segregado, p.quantidade
FROM novo_estoque_posicao p
JOIN novo_estoque_carga c ON c.id = p.carga_id AND c.publicada
LEFT JOIN novo_forecast_catalogo_segregado catalogo ON c.categoria = 'SEGREGADO'
    AND catalogo.fonte = p.fonte AND catalogo.codigo_empresa = p.codigo_empresa
    AND catalogo.cod_segregado::text = p.codigo_local_segregado AND catalogo.ativo
LEFT JOIN municipio m ON m.cod_ibge =
    CASE WHEN c.categoria = 'SEGREGADO' THEN catalogo.cod_ibge ELSE p.cod_ibge END;
