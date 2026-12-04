-- Antas 1 (Hanapin ang Bahagi): add a worked example for the PANAGURI next to the SIMUNO one.
-- worked_example becomes a list; the intro shows one example screen per entry (SIMUNO, then PANAGURI).
-- Safe to run more than once. Undo with 005_bahagi_panaguri_example_rollback.sql.

BEGIN;

UPDATE level SET worked_example = '[{"sentence": "Ang mga bata ay naglalaro sa parke.", "highlight": "Ang mga bata", "label": "SIMUNO", "explain": "Sila ang pinag-uusapan sa pangungusap."}, {"sentence": "Ang mga bata ay naglalaro sa parke.", "highlight": "ay naglalaro sa parke", "label": "PANAGURI", "explain": "Ito ang nagsasabi kung ano ang ginagawa ng mga bata."}]'::jsonb
WHERE id = 1;

COMMIT;
