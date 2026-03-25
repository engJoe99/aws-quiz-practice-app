package com.boghdady.awsqs.dto.quiz;

import jakarta.validation.constraints.NotNull;

public record AnswerSubmissionDto(
        @NotNull Long questionId,
        @NotNull Long selectedChoiceId
) {
}

