package com.boghdady.awsqs.mapper;

import com.boghdady.awsqs.domain.entity.Choice;
import com.boghdady.awsqs.domain.entity.Question;
import com.boghdady.awsqs.dto.importer.ChoiceImportDto;
import com.boghdady.awsqs.dto.importer.QuestionImportDto;
import com.boghdady.awsqs.dto.quiz.ChoiceDto;
import com.boghdady.awsqs.dto.quiz.QuestionDto;
import java.util.Comparator;
import java.util.List;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface QuestionMapper {

    default QuestionDto toDto(Question question) {
        List<ChoiceDto> choices = question.getChoices().stream()
                .sorted(Comparator.comparingLong(Choice::getId))
                .map(choice -> new ChoiceDto(choice.getId(), choice.getText()))
                .toList();
        long correctCount = question.getChoices().stream().filter(Choice::isCorrect).count();
        long displayId = question.getDisplayId() != null ? question.getDisplayId() : question.getId();
        return new QuestionDto(question.getId(), displayId, question.getText(), choices, correctCount > 1);
    }

    List<QuestionDto> toDtoList(List<Question> questions);

    @Mapping(target = "text", source = "questionText")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "displayId", ignore = true)
    Question toEntity(QuestionImportDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "question", ignore = true)
    @Mapping(target = "correct", source = "isCorrect")
    Choice toEntity(ChoiceImportDto dto);

    @AfterMapping
    default void linkChoices(@MappingTarget Question question) {
        if (question.getChoices() != null) {
            question.getChoices().forEach(choice -> choice.setQuestion(question));
        }
    }
}
