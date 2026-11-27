package com.larogramatika.repository;

import com.larogramatika.domain.AcceptedAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AcceptedAnswerRepository extends JpaRepository<AcceptedAnswer, Integer> {

    List<AcceptedAnswer> findByItemIdOrderByIdAsc(Integer itemId);

    List<AcceptedAnswer> findByItemIdInOrderByIdAsc(Collection<Integer> itemIds);
}
