package com.larogramatika.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "island")
@Getter
@Setter
@NoArgsConstructor
public class Island {

    @Id
    private Integer id;

    @Column(nullable = false)
    private int number;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(name = "grading_period", nullable = false, length = 20)
    private String gradingPeriod;
}
