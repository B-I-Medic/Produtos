DROP VIEW necessidade_de_compra;
DROP MATERIALIZED VIEW mv_estoque;

DROP TABLE demanda;
DROP TABLE estoque_interno;
DROP TABLE estoque_segregado;
DROP TABLE vale_permanente;
DROP TABLE produto;
DROP TABLE periodo;
DROP TABLE taxa;

DELETE FROM config_schedule
WHERE job IN ('ATUALIZAR_PRODUTOS', 'ATUALIZAR_ESTOQUE', 'ATUALIZAR_DEMANDA');

DELETE FROM processamento
WHERE entidade IN ('PRODUTOS', 'ESTOQUE', 'DEMANDA');
