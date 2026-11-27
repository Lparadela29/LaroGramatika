package com.larogramatika.repository;

import com.larogramatika.domain.Hint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HintRepository extends JpaRepository<Hint, Integer> {

    Optional<Hint> findByItemIdAndHintLevel(Integer itemId, int hintLevel);
}
