package com.boghdady.awsqs.dto.question;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record SubmitAnswerRequest(
        @NotEmpty List<Long> selectedChoiceIds
) {
}

