package com.larogramatika.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "error_code")
@Getter
@Setter
@NoArgsConstructor
public class ErrorCode {

    @Id
    @Column(length = 40)
    private String code;

    @Column(name = "activity_type", nullable = false, length = 20)
    private String activityType;

    @Column(nullable = false, columnDefinition = "text")
    private String message;

    @Column(name = "is_general", nullable = false)
    private boolean general;
}
