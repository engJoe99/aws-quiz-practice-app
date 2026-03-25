package com.boghdady.awsqs.repository;

import com.boghdady.awsqs.domain.entity.Question;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    @EntityGraph(attributePaths = "choices")
    List<Question> findAll();

    @EntityGraph(attributePaths = "choices")
    Optional<Question> findById(Long id);

    @EntityGraph(attributePaths = "choices")
    List<Question> findAllByOrderByIdAsc();

    boolean existsByText(String text);
}

