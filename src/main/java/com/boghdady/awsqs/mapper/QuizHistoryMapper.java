package com.boghdady.awsqs.mapper;

import com.boghdady.awsqs.domain.entity.QuizAttempt;
import com.boghdady.awsqs.dto.quiz.QuizHistoryItemDto;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface QuizHistoryMapper {

    QuizHistoryItemDto toDto(QuizAttempt attempt);

    List<QuizHistoryItemDto> toDto(List<QuizAttempt> attempts);
}

