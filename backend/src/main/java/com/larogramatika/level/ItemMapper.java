package com.larogramatika.level;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.larogramatika.domain.Item;
import com.larogramatika.level.LevelDtos.ItemDto;
import com.larogramatika.level.LevelDtos.PieceDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Converts items to DTOs without answers. Pieces are shuffled so their order gives no hint. */
@Component
public class ItemMapper {

    /**
     * @param preplacedClauseId for a guided construction item (Isla 3), the first clause to show already placed;
     *                          null otherwise. This is the only part of an answer ever sent to the browser.
     */
    public ItemDto toDto(Item item, Integer preplacedClauseId) {
        List<PieceDto> pieces = new ArrayList<>(item.getPieces().stream()
                .map(p -> new PieceDto(p.getId(), p.getText(), p.getRole()))
                .toList());
        Collections.shuffle(pieces);
        JsonNode content = item.getContent();
        if (preplacedClauseId != null && content instanceof ObjectNode obj) {
            content = obj.deepCopy().put("preplacedClauseId", preplacedClauseId);
        }
        return new ItemDto(item.getId(), item.getItemType(), item.getPrompt(), content, pieces);
    }
}
