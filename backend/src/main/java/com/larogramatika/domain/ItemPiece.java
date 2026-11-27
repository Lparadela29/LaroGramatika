package com.larogramatika.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "item_piece")
@Getter
@Setter
@NoArgsConstructor
public class ItemPiece {

    @Id
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id")
    private Item item;

    @Column(nullable = false, length = 200)
    private String text;

    /** CHUNK, CLAUSE, MARKER, SENTENCE */
    @Column(nullable = false, length = 10)
    private String role;

    @Column(length = 30)
    private String label;

    @Column(name = "error_code", length = 40)
    private String errorCode;
}
