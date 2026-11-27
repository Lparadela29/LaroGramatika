package com.larogramatika.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.larogramatika.domain.AcceptedAnswer;
import com.larogramatika.domain.Item;
import com.larogramatika.domain.ItemPiece;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Answer checking rules (SRS 3.1, 4.1, 4.2). */
class EvaluatorTest {

    private final ObjectMapper json = new ObjectMapper();

    private JsonNode node(String s) throws Exception {
        return json.readTree(s);
    }

    private AcceptedAnswer answer(String arrangement) throws Exception {
        AcceptedAnswer a = new AcceptedAnswer();
        a.setArrangement(node(arrangement));
        return a;
    }

    private ItemPiece piece(int id, String errorCode) {
        ItemPiece p = new ItemPiece();
        p.setId(id);
        p.setText("piece" + id);
        p.setErrorCode(errorCode);
        return p;
    }

    @Test
    void mazeCorrectAndWrongChunk() throws Exception {
        Item item = new Item();
        item.setPieces(List.of(piece(1, null), piece(2, "BAHAGI_SWAP")));
        List<AcceptedAnswer> answers = List.of(answer("{\"pieceId\":1}"));
        MazeEvaluator maze = new MazeEvaluator();

        assertTrue(maze.evaluate(item, answers, node("{\"pieceId\":1}")).correct());
        Evaluation wrong = maze.evaluate(item, answers, node("{\"pieceId\":2}"));
        assertFalse(wrong.correct());
        assertEquals("BAHAGI_SWAP", wrong.errorCode());
    }

    @Test
    void constructionAcceptsAnyListedArrangement() throws Exception {
        List<AcceptedAnswer> answers = List.of(
                answer("{\"clause1\":1,\"marker\":5,\"clause2\":2}"),
                answer("{\"clause1\":2,\"marker\":5,\"clause2\":1}"));
        ConstructionEvaluator ev = new ConstructionEvaluator();
        assertTrue(ev.evaluate(new Item(), answers, node("{\"clause1\":2,\"marker\":5,\"clause2\":1}")).correct());
    }

    @Test
    void constructionExplainsWrongAnswers() throws Exception {
        List<AcceptedAnswer> answers = List.of(answer("{\"clause1\":1,\"marker\":5,\"clause2\":2}"));
        ConstructionEvaluator ev = new ConstructionEvaluator();
        Item item = new Item();

        assertEquals("TAMBALAN_ORDER", ev.evaluate(item, answers, node("{\"clause1\":2,\"marker\":5,\"clause2\":1}")).errorCode());
        assertEquals("TAMBALAN_WRONG_RELATION", ev.evaluate(item, answers, node("{\"clause1\":1,\"marker\":6,\"clause2\":2}")).errorCode());
        assertEquals("TAMBALAN_UNRELATED", ev.evaluate(item, answers, node("{\"clause1\":1,\"marker\":5,\"clause2\":3}")).errorCode());
    }

    @Test
    void paragraphChecksInOrder() throws Exception {
        List<AcceptedAnswer> answers = List.of(answer(
                "{\"rows\":[{\"marker\":10,\"sentence\":1},{\"marker\":11,\"sentence\":2},{\"marker\":12,\"sentence\":3}],"
                        + "\"missing\":20,\"offTopic\":4}"));
        ParagraphEvaluator ev = new ParagraphEvaluator();
        Item item = new Item();
        String ok = "{\"rows\":[{\"marker\":10,\"sentence\":1},{\"marker\":11,\"sentence\":2},{\"marker\":12,\"sentence\":3}],\"missing\":20}";

        assertTrue(ev.evaluate(item, answers, node(ok)).correct());
        assertEquals("TALATA_OFF_TOPIC", ev.evaluate(item, answers, node(ok.replace("\"sentence\":3", "\"sentence\":4"))).errorCode());
        assertEquals("TALATA_MARKER_POSITION", ev.evaluate(item, answers,
                node(ok.replace("\"marker\":10", "\"marker\":99"))).errorCode());
        assertEquals("TALATA_ORDER", ev.evaluate(item, answers, node(
                "{\"rows\":[{\"marker\":10,\"sentence\":2},{\"marker\":11,\"sentence\":1},{\"marker\":12,\"sentence\":3}],\"missing\":20}"))
                .errorCode());
        assertEquals("TAMBALAN_WRONG_RELATION", ev.evaluate(item, answers, node(ok.replace("20", "21"))).errorCode());
    }
}
