package com.larogramatika.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "hint")
@Getter
@Setter
@NoArgsConstructor
public class Hint {

    @Id
    private Integer id;

    @Column(name = "item_id", nullable = false)
    private Integer itemId;

    @Column(name = "hint_level", nullable = false)
    private int hintLevel;

    @Column(nullable = false, columnDefinition = "text")
    private String text;
}
