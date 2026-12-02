-- Undo 003_final_challenge_without_pananda.sql: put the pananda back in the final paragraph step.
BEGIN;

UPDATE level SET items_per_session = 7, intro_text = 'Ito na ang huling hamon! Bubuo ka ng sarili mong talata.|Una, bubuo ka ng mga SUGNAY mula sa PANAGURI at SIMUNO.|Pagkatapos, pagdudugtungin mo ang dalawang sugnay gamit ang PANGATNIG para maging TAMBALANG PANGUNGUSAP.|Sa wakas, aayusin mo ang mga tambalang pangungusap gamit ang PANANDA para maging TALATA.' WHERE id = 11;
UPDATE item SET prompt = 'Hakbang 7 ng 7: Ayusin ang mga tambalang pangungusap para makabuo ng talata.', content = '{"set": 1, "step": 7, "title": "Ang Aming Paglilinis ng Bakuran"}'::jsonb WHERE id = 66;
INSERT INTO item_piece (id, item_id, text, role, label, error_code) VALUES (279, 66, 'Una', 'MARKER', 'PANANDA', NULL);
INSERT INTO item_piece (id, item_id, text, role, label, error_code) VALUES (280, 66, 'Pagkatapos', 'MARKER', 'PANANDA', NULL);
INSERT INTO item_piece (id, item_id, text, role, label, error_code) VALUES (281, 66, 'Sa wakas', 'MARKER', 'PANANDA', NULL);
INSERT INTO item_piece (id, item_id, text, role, label, error_code) VALUES (282, 66, 'Dahil dito', 'MARKER', 'PANANDA', NULL);
UPDATE accepted_answer SET arrangement = '{"rows": [{"marker": 279, "sentence": 275}, {"marker": 280, "sentence": 276}, {"marker": 281, "sentence": 277}], "offTopic": 278}'::jsonb, explanation = 'Una, kumuha ng walis si Ate, at kumuha ng kalaykay si Kuya. Pagkatapos, nagwalis ng mga dahon ang magkapatid, kaya luminis ang aming bakuran. Sa wakas, napagod ang magkapatid, pero natuwa si Nanay.' WHERE id = 72;
UPDATE hint SET text = 'Ang ''Una'' ay para sa simula, ang ''Pagkatapos'' ay sa gitna, at ang ''Sa wakas'' ay sa huli.' WHERE id = 132;
UPDATE item SET prompt = 'Hakbang 7 ng 7: Ayusin ang mga tambalang pangungusap para makabuo ng talata.', content = '{"set": 2, "step": 7, "title": "Ang Paghahanda sa Paaralan"}'::jsonb WHERE id = 73;
INSERT INTO item_piece (id, item_id, text, role, label, error_code) VALUES (320, 73, 'Una', 'MARKER', 'PANANDA', NULL);
INSERT INTO item_piece (id, item_id, text, role, label, error_code) VALUES (321, 73, 'Pagkatapos', 'MARKER', 'PANANDA', NULL);
INSERT INTO item_piece (id, item_id, text, role, label, error_code) VALUES (322, 73, 'Sa wakas', 'MARKER', 'PANANDA', NULL);
INSERT INTO item_piece (id, item_id, text, role, label, error_code) VALUES (323, 73, 'Dahil dito', 'MARKER', 'PANANDA', NULL);
UPDATE accepted_answer SET arrangement = '{"rows": [{"marker": 320, "sentence": 316}, {"marker": 321, "sentence": 317}, {"marker": 322, "sentence": 318}], "offTopic": 319}'::jsonb, explanation = 'Una, naligo si Lito, at nagluto ng almusal si Nanay. Pagkatapos, malakas ang ulan, pero may dalang payong si Lito. Sa wakas, tumunog ang kampana, kaya pumasok sa silid-aralan ang mga bata.' WHERE id = 82;
UPDATE hint SET text = 'Ang ''Una'' ay para sa simula, ang ''Pagkatapos'' ay sa gitna, at ang ''Sa wakas'' ay sa huli.' WHERE id = 146;
UPDATE item SET prompt = 'Hakbang 7 ng 7: Ayusin ang mga tambalang pangungusap para makabuo ng talata.', content = '{"set": 3, "step": 7, "title": "Ang Pagtatanim sa Hardin"}'::jsonb WHERE id = 80;
INSERT INTO item_piece (id, item_id, text, role, label, error_code) VALUES (361, 80, 'Una', 'MARKER', 'PANANDA', NULL);
INSERT INTO item_piece (id, item_id, text, role, label, error_code) VALUES (362, 80, 'Pagkatapos', 'MARKER', 'PANANDA', NULL);
INSERT INTO item_piece (id, item_id, text, role, label, error_code) VALUES (363, 80, 'Sa wakas', 'MARKER', 'PANANDA', NULL);
INSERT INTO item_piece (id, item_id, text, role, label, error_code) VALUES (364, 80, 'Dahil dito', 'MARKER', 'PANANDA', NULL);
UPDATE accepted_answer SET arrangement = '{"rows": [{"marker": 361, "sentence": 357}, {"marker": 362, "sentence": 358}, {"marker": 363, "sentence": 359}], "offTopic": 360}'::jsonb, explanation = 'Una, naghukay ng lupa si Tatay, at nagdala ng mga buto si Ana. Pagkatapos, tuyo ang lupa, kaya nagbuhos ng tubig si Ana. Sa wakas, sumikat ang araw, kaya tumubo ang maliliit na halaman.' WHERE id = 91;
UPDATE hint SET text = 'Ang ''Una'' ay para sa simula, ang ''Pagkatapos'' ay sa gitna, at ang ''Sa wakas'' ay sa huli.' WHERE id = 160;

COMMIT;
