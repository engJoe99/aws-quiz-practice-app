package com.boghdady.awsqs.dto.question;

import java.util.List;

public record QuestionResultDto(
        boolean correct,
        List<Long> correctAnswers,
        List<Long> selectedAnswers,
        String explanation
) {
}

