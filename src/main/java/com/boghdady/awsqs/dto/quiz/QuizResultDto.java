package com.boghdady.awsqs.dto.quiz;

import java.time.Instant;
import java.util.List;

public record QuizResultDto(
        Long attemptId,
        Integer score,
        Integer totalQuestions,
        Double percentage,
        Instant submittedAt,
        List<QuestionResultDto> details
) {
}

