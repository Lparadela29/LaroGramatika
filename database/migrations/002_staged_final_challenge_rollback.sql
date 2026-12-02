-- Undo 002_staged_final_challenge.sql: bring back the old paragraph-only final challenge.
-- The new items stay in the database (inactive) because learners' answers may point to them.

BEGIN;

UPDATE level SET items_per_session = 3, intro_text = 'Ito na ang huling hamon!|Ayusin ang mga tambalang pangungusap at mga pananda para makabuo ng talata.' WHERE id = 11;
UPDATE item SET is_active = FALSE WHERE level_id = 11 AND id BETWEEN 60 AND 80;
UPDATE item SET is_active = TRUE  WHERE id IN (57, 58, 59);

COMMIT;
