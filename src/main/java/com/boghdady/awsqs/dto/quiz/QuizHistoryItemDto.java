package com.boghdady.awsqs.dto.quiz;

import java.time.Instant;

public record QuizHistoryItemDto(
        Long attemptId,
        Integer score,
        Integer totalQuestions,
        Double percentage,
        Instant submittedAt
) {
}

