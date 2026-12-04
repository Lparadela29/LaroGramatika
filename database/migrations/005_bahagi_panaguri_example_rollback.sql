-- Undo 005_bahagi_panaguri_example.sql: Antas 1 goes back to the SIMUNO example only.

BEGIN;

UPDATE level SET worked_example = '{"sentence": "Ang mga bata ay naglalaro sa parke.", "highlight": "Ang mga bata", "label": "SIMUNO", "explain": "Sila ang pinag-uusapan sa pangungusap."}'::jsonb
WHERE id = 1;

COMMIT;
