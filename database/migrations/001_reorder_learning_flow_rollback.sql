-- Undo 001_reorder_learning_flow.sql: restore the original island names and level order.

BEGIN;

UPDATE island SET name = 'Isla ng Tambalan' WHERE id = 3;
UPDATE island SET name = 'Isla ng Talata'   WHERE id = 4;

UPDATE level SET order_no = order_no + 100 WHERE id BETWEEN 1 AND 11;

UPDATE level AS l SET island_id = v.island_id, order_no = v.order_no
FROM (VALUES
    (1, 1, 1), (2, 1, 2),
    (3, 2, 1), (4, 2, 2),
    (5, 3, 1), (6, 3, 2), (7, 3, 3),
    (8, 4, 1), (9, 4, 2), (10, 4, 3), (11, 4, 4)
) AS v(id, island_id, order_no)
WHERE l.id = v.id;

COMMIT;
