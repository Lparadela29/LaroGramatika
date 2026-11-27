package com.larogramatika.level;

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

    public ItemDto toDto(Item item) {
        List<PieceDto> pieces = new ArrayList<>(item.getPieces().stream()
                .map(p -> new PieceDto(p.getId(), p.getText(), p.getRole()))
                .toList());
        Collections.shuffle(pieces);
        return new ItemDto(item.getId(), item.getItemType(), item.getPrompt(), item.getContent(), pieces);
    }
}
