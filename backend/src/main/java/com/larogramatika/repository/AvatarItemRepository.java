package com.larogramatika.repository;

import com.larogramatika.domain.AvatarItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AvatarItemRepository extends JpaRepository<AvatarItem, Integer> {

    List<AvatarItem> findAllByOrderByIdAsc();
}
