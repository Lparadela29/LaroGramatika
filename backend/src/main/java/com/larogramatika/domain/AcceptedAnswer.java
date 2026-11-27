package com.larogramatika.domain;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "accepted_answer")
@Getter
@Setter
@NoArgsConstructor
public class AcceptedAnswer {

    @Id
    private Integer id;

    @Column(name = "item_id", nullable = false)
    private Integer itemId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private JsonNode arrangement;

    @Column(nullable = false, columnDefinition = "text")
    private String explanation;
}
