package com.boghdady.awsqs.dto.quiz;

import java.util.List;

public record QuestionDto(
        Long id,
        String text,
        List<ChoiceDto> choices,
        boolean multipleAnswers
) {
}

