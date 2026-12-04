package com.larogramatika.domain;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "level")
@Getter
@Setter
@NoArgsConstructor
public class Level {

    @Id
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "island_id")
    private Island island;

    @Column(name = "order_no", nullable = false)
    private int orderNo;

    @Column(nullable = false, length = 60)
    private String title;

    /** MAZE_BAHAGI, MAZE_SUGNAY, MAZE_TAMBALAN, MAZE_PANANDA, BUILD_TAMBALAN, BUILD_TALATA */
    @Column(name = "activity_type", nullable = false, length = 20)
    private String activityType;

    @Column(nullable = false, length = 100)
    private String competency;

    @Column(name = "items_per_session", nullable = false)
    private int itemsPerSession;

    @Column(name = "intro_text", nullable = false, columnDefinition = "text")
    private String introText;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "worked_example", nullable = false, columnDefinition = "jsonb")
    private JsonNode workedExample;

    /** Hidden levels (FALSE) are kept for past attempts but left out of the map, unlocking and badges. */
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public boolean isMaze() {
        return activityType != null && activityType.startsWith("MAZE_");
    }
}
