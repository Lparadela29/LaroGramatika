package com.larogramatika.domain;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "badge")
@Getter
@Setter
@NoArgsConstructor
public class Badge {

    @Id
    private Integer id;

    @Column(nullable = false, length = 30)
    private String code;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(name = "criteria_text", nullable = false, length = 200)
    private String criteriaText;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "criteria_rule", nullable = false, columnDefinition = "jsonb")
    private JsonNode criteriaRule;

    @Column(name = "avatar_item_id", nullable = false)
    private Integer avatarItemId;
}
