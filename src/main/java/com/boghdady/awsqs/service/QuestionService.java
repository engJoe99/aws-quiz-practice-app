package com.boghdady.awsqs.service;

import com.boghdady.awsqs.domain.entity.Question;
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
        return questionMapper.toDtoList(questionRepository.findAllByOrderByDisplayIdAsc());
    }

    @Transactional(readOnly = true)
    public QuestionDto getQuestionById(Long questionId) {
        return questionMapper.toDto(findQuestionById(questionId));
    }

    @Transactional(readOnly = true)
    public QuestionDto getQuestionByDisplayId(Long displayId) {
        return questionMapper.toDto(questionRepository.findByDisplayId(displayId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + displayId)));
    }

    @Transactional(readOnly = true)
    public QuestionDto getNextQuestion(Long currentId) {
        List<Question> ordered = getOrderedQuestions();
        int currentIndex = findIndexByInternalId(ordered, currentId);
        if (currentIndex >= ordered.size() - 1) {
            throw new ResourceNotFoundException("No next question for id: " + currentId);
        }
        return questionMapper.toDto(ordered.get(currentIndex + 1));
    }

    @Transactional(readOnly = true)
    public QuestionDto getPreviousQuestion(Long currentId) {
        List<Question> ordered = getOrderedQuestions();
        int currentIndex = findIndexByInternalId(ordered, currentId);
        if (currentIndex <= 0) {
            throw new ResourceNotFoundException("No previous question for id: " + currentId);
        }
        return questionMapper.toDto(ordered.get(currentIndex - 1));
    }

    @Transactional(readOnly = true)
    public QuestionResultDto evaluateAnswer(Long questionId, List<Long> selectedChoiceIds) {
        if (selectedChoiceIds == null || selectedChoiceIds.isEmpty()) {
            throw new BadRequestException("Please select at least one answer");
        }

        var question = findQuestionById(questionId);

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

    private List<Question> getOrderedQuestions() {
        return questionRepository.findAllByOrderByDisplayIdAsc();
    }

    private Question findQuestionById(Long questionId) {
        return questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + questionId));
    }

    private int findIndexByInternalId(List<Question> orderedQuestions, Long requestedId) {
        for (int i = 0; i < orderedQuestions.size(); i++) {
            if (orderedQuestions.get(i).getId().equals(requestedId)) {
                return i;
            }
        }
        throw new ResourceNotFoundException("Question not found: " + requestedId);
    }
}

