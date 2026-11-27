package com.larogramatika.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "avatar_item")
@Getter
@Setter
@NoArgsConstructor
public class AvatarItem {

    @Id
    private Integer id;

    @Column(nullable = false, length = 30)
    private String code;

    @Column(nullable = false, length = 50)
    private String name;

    /** HAT, FACE, BACK */
    @Column(nullable = false, length = 10)
    private String slot;

    /** Image URL or emoji placeholder until final art is ready. */
    @Column(name = "image_url", nullable = false, length = 200)
    private String imageUrl;
}
