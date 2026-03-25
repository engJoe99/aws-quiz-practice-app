package com.boghdady.awsqs.dto.quiz;

import java.util.List;

public record QuestionDto(
        Long id,
        Long displayId,
        String text,
        List<ChoiceDto> choices,
        boolean multipleAnswers
) {
}

