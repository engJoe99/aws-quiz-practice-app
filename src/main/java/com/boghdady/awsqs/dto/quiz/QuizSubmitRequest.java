package com.boghdady.awsqs.dto.quiz;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record QuizSubmitRequest(
        @NotEmpty List<@Valid AnswerSubmissionDto> answers
) {
}

