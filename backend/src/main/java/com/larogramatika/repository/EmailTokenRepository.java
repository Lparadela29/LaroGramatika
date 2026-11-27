package com.larogramatika.repository;

import com.larogramatika.domain.EmailToken;
import com.larogramatika.domain.TokenType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface EmailTokenRepository extends JpaRepository<EmailToken, UUID> {

    Optional<EmailToken> findByTokenHash(String tokenHash);

    @Modifying
    @Query("UPDATE EmailToken t SET t.usedAt = :now WHERE t.learner.id = :learnerId AND t.type = :type AND t.usedAt IS NULL")
    int invalidateAll(@Param("learnerId") UUID learnerId, @Param("type") TokenType type, @Param("now") LocalDateTime now);
}
