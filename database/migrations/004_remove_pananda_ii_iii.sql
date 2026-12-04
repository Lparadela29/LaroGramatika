-- Isla ng Pananda: remove Detektib ng Pananda II and III (levels 4 and 6). They repeated level 2.
--   Isla 3 Pananda : Detektib ng Pananda I -> Detektib ng Pananda II (was IV, level 9)
--
-- The two levels are hidden (is_active = FALSE), not deleted, so sessions, attempts and item events
-- that point to them are kept for the research team. Their order_no moves past 100 to free position 2.
-- Island and badge rules only count active levels, so learners who never played them are not blocked.
-- Safe to run more than once. Undo with 004_remove_pananda_ii_iii_rollback.sql.

BEGIN;

ALTER TABLE level ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT TRUE;

UPDATE level SET is_active = FALSE, order_no = 102 WHERE id = 4;
UPDATE level SET is_active = FALSE, order_no = 103 WHERE id = 6;
UPDATE level SET order_no = 2, title = 'Detektib ng Pananda II' WHERE id = 9;

COMMIT;
