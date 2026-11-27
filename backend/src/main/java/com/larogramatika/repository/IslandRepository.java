package com.larogramatika.repository;

import com.larogramatika.domain.Island;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IslandRepository extends JpaRepository<Island, Integer> {

    List<Island> findAllByOrderByNumberAsc();
}
