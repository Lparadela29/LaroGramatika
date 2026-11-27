package com.larogramatika.repository;

import com.larogramatika.domain.Level;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LevelRepository extends JpaRepository<Level, Integer> {

    List<Level> findByIslandIdOrderByOrderNoAsc(Integer islandId);

    List<Level> findByActivityType(String activityType);
}
