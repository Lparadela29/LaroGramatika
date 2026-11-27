package com.larogramatika.repository;

import com.larogramatika.domain.Learner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LearnerRepository extends JpaRepository<Learner, UUID> {

    boolean existsByNicknameIgnoreCase(String nickname);

    Optional<Learner> findByNicknameIgnoreCase(String nickname);
}
