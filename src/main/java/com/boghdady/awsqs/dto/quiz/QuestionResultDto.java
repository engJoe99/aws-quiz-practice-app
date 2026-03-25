package com.boghdady.awsqs.dto.quiz;

public record QuestionResultDto(
        Long questionId,
        String questionText,
        Long selectedChoiceId,
        String selectedChoiceText,
        Long correctChoiceId,
        String correctChoiceText,
        boolean correct
) {
}

