package com.larogramatika.repository;

import com.larogramatika.domain.Badge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BadgeRepository extends JpaRepository<Badge, Integer> {

    List<Badge> findAllByOrderByIdAsc();

    Optional<Badge> findByAvatarItemId(Integer avatarItemId);
}
