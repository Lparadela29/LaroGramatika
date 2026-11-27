package com.larogramatika.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "system_setting")
@Getter
@Setter
@NoArgsConstructor
public class SystemSetting {

    @Id
    @Column(length = 50)
    private String key;

    @Column(nullable = false, length = 100)
    private String value;

    @Column(length = 200)
    private String description;
}
