package com.larogramatika.repository;

import com.larogramatika.domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Integer> {

    List<Item> findByLevelIdAndActiveTrue(Integer levelId);

    List<Item> findByIdIn(Collection<Integer> ids);
}
