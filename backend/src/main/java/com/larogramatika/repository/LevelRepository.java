package com.larogramatika.repository;

import com.larogramatika.domain.Level;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LevelRepository extends JpaRepository<Level, Integer> {

    /** Every level with its island in one query, in map order (island number, then level order). */
    @Query("select l from Level l join fetch l.island i order by i.number, l.orderNo")
    List<Level> findAllInMapOrder();

    List<Level> findByActivityType(String activityType);
}
