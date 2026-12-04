-- Undo 004_remove_pananda_ii_iii.sql: bring back Detektib ng Pananda II and III (levels 4 and 6).
-- Run this together with a back end that does not read level.is_active, or keep the column (it is harmless).

BEGIN;

UPDATE level SET order_no = 104, title = 'Detektib ng Pananda IV' WHERE id = 9;
UPDATE level SET is_active = TRUE, order_no = 2 WHERE id = 4;
UPDATE level SET is_active = TRUE, order_no = 3 WHERE id = 6;
UPDATE level SET order_no = 4 WHERE id = 9;

COMMIT;
