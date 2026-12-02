-- Final challenge (Huling Hamon): remove the pananda from the paragraph step.
-- Learners now put the three tambalang pangungusap they built in story order (simula, gitna, wakas)
-- and leave out the off-topic sentence, so the level stays focused on tambalang pangungusap.
-- Changes items 66, 73 and 80 (step 7 of each story) and the level intro. Generated from the seed diff.
-- Undo with 003_final_challenge_without_pananda_rollback.sql.
BEGIN;

DELETE FROM item_piece WHERE id = 279;
DELETE FROM item_piece WHERE id = 280;
DELETE FROM item_piece WHERE id = 281;
DELETE FROM item_piece WHERE id = 282;
DELETE FROM item_piece WHERE id = 320;
DELETE FROM item_piece WHERE id = 321;
DELETE FROM item_piece WHERE id = 322;
DELETE FROM item_piece WHERE id = 323;
DELETE FROM item_piece WHERE id = 361;
DELETE FROM item_piece WHERE id = 362;
DELETE FROM item_piece WHERE id = 363;
DELETE FROM item_piece WHERE id = 364;
UPDATE level SET items_per_session = 7, intro_text = 'Ito na ang huling hamon! Bubuo ka ng sarili mong talata.|Una, bubuo ka ng mga SUGNAY mula sa PANAGURI at SIMUNO.|Pagkatapos, pagdudugtungin mo ang dalawang sugnay gamit ang PANGATNIG para maging TAMBALANG PANGUNGUSAP.|Sa wakas, aayusin mo ang mga tambalang pangungusap ayon sa pagkakasunod-sunod ng kuwento para maging TALATA.' WHERE id = 11;
UPDATE item SET prompt = 'Hakbang 7 ng 7: Ayusin ang mga tambalang pangungusap para makabuo ng talata.', content = '{"set": 1, "step": 7, "title": "Ang Aming Paglilinis ng Bakuran", "sentencesOnly": true}'::jsonb WHERE id = 66;
UPDATE accepted_answer SET arrangement = '{"rows": [{"sentence": 275}, {"sentence": 276}, {"sentence": 277}], "offTopic": 278}'::jsonb, explanation = 'Kumuha ng walis si Ate, at kumuha ng kalaykay si Kuya. Nagwalis ng mga dahon ang magkapatid, kaya luminis ang aming bakuran. Napagod ang magkapatid, pero natuwa si Nanay.' WHERE id = 72;
UPDATE hint SET text = 'Basahin ang bawat tambalang pangungusap. Alin ang nangyari sa simula, sa gitna, at sa huli?' WHERE id = 132;
UPDATE item SET prompt = 'Hakbang 7 ng 7: Ayusin ang mga tambalang pangungusap para makabuo ng talata.', content = '{"set": 2, "step": 7, "title": "Ang Paghahanda sa Paaralan", "sentencesOnly": true}'::jsonb WHERE id = 73;
UPDATE accepted_answer SET arrangement = '{"rows": [{"sentence": 316}, {"sentence": 317}, {"sentence": 318}], "offTopic": 319}'::jsonb, explanation = 'Naligo si Lito, at nagluto ng almusal si Nanay. Malakas ang ulan, pero may dalang payong si Lito. Tumunog ang kampana, kaya pumasok sa silid-aralan ang mga bata.' WHERE id = 82;
UPDATE hint SET text = 'Basahin ang bawat tambalang pangungusap. Alin ang nangyari sa simula, sa gitna, at sa huli?' WHERE id = 146;
UPDATE item SET prompt = 'Hakbang 7 ng 7: Ayusin ang mga tambalang pangungusap para makabuo ng talata.', content = '{"set": 3, "step": 7, "title": "Ang Pagtatanim sa Hardin", "sentencesOnly": true}'::jsonb WHERE id = 80;
UPDATE accepted_answer SET arrangement = '{"rows": [{"sentence": 357}, {"sentence": 358}, {"sentence": 359}], "offTopic": 360}'::jsonb, explanation = 'Naghukay ng lupa si Tatay, at nagdala ng mga buto si Ana. Tuyo ang lupa, kaya nagbuhos ng tubig si Ana. Sumikat ang araw, kaya tumubo ang maliliit na halaman.' WHERE id = 91;
UPDATE hint SET text = 'Basahin ang bawat tambalang pangungusap. Alin ang nangyari sa simula, sa gitna, at sa huli?' WHERE id = 160;

COMMIT;
