package com.boghdady.awsqs.service;

import com.boghdady.awsqs.dto.question.QuestionResultDto;
import com.boghdady.awsqs.dto.quiz.QuestionDto;
import com.boghdady.awsqs.exception.BadRequestException;
import com.boghdady.awsqs.exception.ResourceNotFoundException;
import com.boghdady.awsqs.mapper.QuestionMapper;
import com.boghdady.awsqs.repository.QuestionRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionMapper questionMapper;

    public List<QuestionDto> getQuestions() {
        return questionMapper.toDtoList(questionRepository.findAllByOrderByIdAsc());
    }

    @Transactional(readOnly = true)
    public QuestionResultDto evaluateAnswer(Long questionId, List<Long> selectedChoiceIds) {
        if (selectedChoiceIds == null || selectedChoiceIds.isEmpty()) {
            throw new BadRequestException("Please select at least one answer");
        }

        var question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + questionId));

        Set<Long> selectedSet = new HashSet<>(selectedChoiceIds);
        if (selectedSet.size() != selectedChoiceIds.size()) {
            throw new BadRequestException("Duplicate selected answers are not allowed");
        }

        Set<Long> questionChoiceIds = question.getChoices().stream()
                .map(choice -> choice.getId())
                .collect(java.util.stream.Collectors.toSet());

        if (!questionChoiceIds.containsAll(selectedSet)) {
            throw new BadRequestException("One or more selected answers do not belong to question: " + questionId);
        }

        List<Long> correctAnswers = question.getChoices().stream()
                .filter(choice -> choice.isCorrect())
                .map(choice -> choice.getId())
                .sorted()
                .toList();

        List<Long> selectedAnswers = selectedSet.stream().sorted().toList();
        boolean correct = new HashSet<>(correctAnswers).equals(selectedSet);

        return new QuestionResultDto(correct, correctAnswers, selectedAnswers, null);
    }
}

