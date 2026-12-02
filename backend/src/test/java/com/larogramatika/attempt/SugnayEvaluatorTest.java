package com.larogramatika.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.larogramatika.domain.AcceptedAnswer;
import com.larogramatika.domain.Item;
import com.larogramatika.domain.ItemPiece;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Final challenge step: building two sugnay from panaguri and simuno. */
class SugnayEvaluatorTest {

    private final ObjectMapper json = new ObjectMapper();
    private final SugnayEvaluator evaluator = new SugnayEvaluator();

    // 1 "tuyo" (P)  2 "ang lupa" (S)  3 "nagbuhos ng tubig" (P)  4 "si Ana" (S)  5 "ng tubig" (fragment)
    private final Item item = item(
            piece(1, "PANAGURI", null), piece(2, "SIMUNO", null),
            piece(3, "PANAGURI", null), piece(4, "SIMUNO", null),
            piece(5, "BAHAGI LANG", "SUGNAY_INCOMPLETE"));
    private final List<AcceptedAnswer> answers = List.of(answer(
            "{\"sugnay\":[{\"panaguri\":1,\"simuno\":2},{\"panaguri\":3,\"simuno\":4}]}"));

    @Test
    void correctInEitherOrder() throws Exception {
        assertTrue(evaluator.evaluate(item, answers, sugnay(1, 2, 3, 4)).correct());
        assertTrue(evaluator.evaluate(item, answers, sugnay(3, 4, 1, 2)).correct());
    }

    @Test
    void fragmentIsExplained() throws Exception {
        Evaluation e = evaluator.evaluate(item, answers, sugnay(1, 2, 5, 4));
        assertEquals("SUGNAY_INCOMPLETE", e.errorCode());
        assertEquals(5, e.chosenPieceId());
    }

    @Test
    void simunoAndPanaguriSwapped() throws Exception {
        Evaluation e = evaluator.evaluate(item, answers, sugnay(2, 1, 3, 4));
        assertEquals(SugnayEvaluator.SWAP, e.errorCode());
        assertEquals(2, e.chosenPieceId());
    }

    @Test
    void simunoThatDoesNotFitItsPanaguri() throws Exception {
        // "Tuyo si Ana" / "Nagbuhos ng tubig ang lupa"
        Evaluation e = evaluator.evaluate(item, answers, sugnay(1, 4, 3, 2));
        assertEquals(SugnayEvaluator.WRONG_PAIR, e.errorCode());
    }

    @Test
    void paragraphWithoutBlankNeedsNoPangatnig() throws Exception {
        ParagraphEvaluator paragraph = new ParagraphEvaluator();
        List<AcceptedAnswer> para = List.of(answer(
                "{\"rows\":[{\"marker\":10,\"sentence\":1},{\"marker\":11,\"sentence\":2},{\"marker\":12,\"sentence\":3}],\"offTopic\":4}"));
        JsonNode response = json.readTree(
                "{\"rows\":[{\"marker\":10,\"sentence\":1},{\"marker\":11,\"sentence\":2},{\"marker\":12,\"sentence\":3}]}");
        assertTrue(paragraph.evaluate(new Item(), para, response).correct());
    }

    @Test
    void paragraphOfSentencesOnly() throws Exception {
        ParagraphEvaluator paragraph = new ParagraphEvaluator();
        List<AcceptedAnswer> para = List.of(answer(
                "{\"rows\":[{\"sentence\":1},{\"sentence\":2},{\"sentence\":3}],\"offTopic\":4}"));
        assertTrue(paragraph.evaluate(new Item(), para,
                json.readTree("{\"rows\":[{\"sentence\":1},{\"sentence\":2},{\"sentence\":3}]}")).correct());
        assertEquals("TALATA_ORDER", paragraph.evaluate(new Item(), para,
                json.readTree("{\"rows\":[{\"sentence\":3},{\"sentence\":2},{\"sentence\":1}]}")).errorCode());
        assertEquals("TALATA_OFF_TOPIC", paragraph.evaluate(new Item(), para,
                json.readTree("{\"rows\":[{\"sentence\":1},{\"sentence\":4},{\"sentence\":3}]}")).errorCode());
    }

    private JsonNode sugnay(int p1, int s1, int p2, int s2) throws Exception {
        return json.readTree("{\"sugnay\":[{\"panaguri\":" + p1 + ",\"simuno\":" + s1 + "},{\"panaguri\":" + p2
                + ",\"simuno\":" + s2 + "}]}");
    }

    private AcceptedAnswer answer(String arrangement) {
        try {
            AcceptedAnswer a = new AcceptedAnswer();
            a.setArrangement(json.readTree(arrangement));
            return a;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static ItemPiece piece(int id, String label, String errorCode) {
        ItemPiece p = new ItemPiece();
        p.setId(id);
        p.setText("piece" + id);
        p.setLabel(label);
        p.setErrorCode(errorCode);
        return p;
    }

    private static Item item(ItemPiece... pieces) {
        Item i = new Item();
        i.setPieces(List.of(pieces));
        return i;
    }
}
