package com.boghdady.awsqs.dto.importer;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record ChoiceImportDto(
        @NotBlank String text,
        boolean isCorrect
) {
}

