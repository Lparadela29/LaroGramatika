-- Reorder the learning flow toward the main objective: building tambalang pangungusap.
--   Isla 1 Bahagi   : Hanapin ang Bahagi (simuno at panaguri)
--   Isla 2 Sugnay   : Hanapin ang Sugnay -> Hanapin ang Tambalan
--   Isla 3 Pananda  : Detektib ng Pananda I -> II -> III -> IV
--   Isla 4 Tambalan : Buuin ang Tambalan -> Hanapin ang Tambalan II -> Buuin ang Tambalan II -> Huling Hamon: Talata
--
-- Only island names and each level's island/position change. Level ids, items, answers, hints,
-- rules and every learner's saved progress stay as they are. Safe to run more than once.
-- Undo with 001_reorder_learning_flow_rollback.sql.

BEGIN;

UPDATE island SET name = 'Isla ng Pananda'  WHERE id = 3;
UPDATE island SET name = 'Isla ng Tambalan' WHERE id = 4;

-- UNIQUE (island_id, order_no): move every level to a free position first, then to its final one.
UPDATE level SET order_no = order_no + 100 WHERE id BETWEEN 1 AND 11;

UPDATE level AS l SET island_id = v.island_id, order_no = v.order_no
FROM (VALUES
    (1, 1, 1),   -- Hanapin ang Bahagi
    (3, 2, 1),   -- Hanapin ang Sugnay
    (5, 2, 2),   -- Hanapin ang Tambalan
    (2, 3, 1),   -- Detektib ng Pananda I
    (4, 3, 2),   -- Detektib ng Pananda II
    (6, 3, 3),   -- Detektib ng Pananda III
    (9, 3, 4),   -- Detektib ng Pananda IV
    (7, 4, 1),   -- Buuin ang Tambalan
    (8, 4, 2),   -- Hanapin ang Tambalan II
    (10, 4, 3),  -- Buuin ang Tambalan II
    (11, 4, 4)   -- Huling Hamon: Bumuo ng Talata
) AS v(id, island_id, order_no)
WHERE l.id = v.id;

COMMIT;
