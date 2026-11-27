package com.larogramatika.repository;

import com.larogramatika.domain.ErrorCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ErrorCodeRepository extends JpaRepository<ErrorCode, String> {

    Optional<ErrorCode> findFirstByActivityTypeAndGeneralTrue(String activityType);
}
