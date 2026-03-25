package com.boghdady.awsqs.repository;

import com.boghdady.awsqs.domain.entity.UserAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAnswerRepository extends JpaRepository<UserAnswer, Long> {
}

