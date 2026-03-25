package com.boghdady.awsqs.dto.importer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record QuestionImportDto(
        Long id,
        @NotBlank String questionText,
        @NotEmpty @Valid List<ChoiceImportDto> choices
) {
}

