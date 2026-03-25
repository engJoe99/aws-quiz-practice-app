package com.boghdady.awsqs.repository;

import com.boghdady.awsqs.domain.entity.QuizAttempt;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    @EntityGraph(attributePaths = {"answers", "answers.question", "answers.selectedChoice", "user"})
    List<QuizAttempt> findByUserIdOrderBySubmittedAtDesc(Long userId);
}

