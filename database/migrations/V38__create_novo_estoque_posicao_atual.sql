CREATE VIEW novo_estoque_posicao_atual AS
SELECT p.id, p.carga_id, p.fonte, c.categoria, c.referencia_em,
       p.codigo_empresa, p.codigo_produto,
       CASE WHEN c.categoria = 'SEGREGADO' THEN catalogo.cod_ibge ELSE p.cod_ibge END AS cod_ibge,
       m.descricao AS municipio,
       p.lote_id, p.codigo_local_segregado, p.quantidade
FROM novo_estoque_posicao p
JOIN novo_estoque_carga c ON c.id = p.carga_id AND c.publicada
LEFT JOIN empresa e ON c.categoria = 'SEGREGADO'
    AND e.viman = p.fonte AND e.codigo_empresa = p.codigo_empresa
    AND e.possui_estoque_segregado
LEFT JOIN estoque_segregado_catalogo catalogo ON catalogo.id_empresa = e.id
    AND catalogo.cod_segregado::text = p.codigo_local_segregado AND catalogo.ativo
LEFT JOIN municipio m ON m.cod_ibge =
    CASE WHEN c.categoria = 'SEGREGADO' THEN catalogo.cod_ibge ELSE p.cod_ibge END;
