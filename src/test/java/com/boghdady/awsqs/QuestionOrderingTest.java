package com.boghdady.awsqs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.boghdady.awsqs.domain.entity.Choice;
import com.boghdady.awsqs.domain.entity.Question;
import com.boghdady.awsqs.dto.quiz.QuestionDto;
import com.boghdady.awsqs.repository.QuestionRepository;
import com.boghdady.awsqs.service.QuestionService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class QuestionOrderingTest {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuestionService questionService;

    @BeforeEach
    void clean() {
        questionRepository.deleteAll();
    }

    @Test
    void shouldReturnQuestionsInStableIdAscendingOrderAcrossCalls() {
        saveQuestion("Question B");
        saveQuestion("Question A");
        saveQuestion("Question C");

        List<QuestionDto> firstCall = questionService.getQuestions();
        List<QuestionDto> secondCall = questionService.getQuestions();

        List<Long> firstIds = firstCall.stream().map(QuestionDto::id).toList();
        List<Long> secondIds = secondCall.stream().map(QuestionDto::id).toList();

        assertEquals(firstIds, secondIds);

        List<Long> sorted = new ArrayList<>(firstIds);
        sorted.sort(Comparator.naturalOrder());
        assertEquals(sorted, firstIds);
    }

    @Test
    void shouldNavigateToNextAndPreviousQuestionById() {
        saveQuestion("Question 1");
        saveQuestion("Question 2");
        saveQuestion("Question 3");

        List<QuestionDto> ordered = questionService.getQuestions();
        Long firstId = ordered.get(0).id();
        Long secondId = ordered.get(1).id();

        QuestionDto next = questionService.getNextQuestion(firstId);
        QuestionDto previous = questionService.getPreviousQuestion(secondId);

        assertEquals(secondId, next.id());
        assertEquals(firstId, previous.id());
    }

    private void saveQuestion(String text) {
        Question question = Question.builder()
                .text(text)
                .build();

        Choice c1 = Choice.builder()
                .question(question)
                .text("Option 1")
                .correct(true)
                .build();

        Choice c2 = Choice.builder()
                .question(question)
                .text("Option 2")
                .correct(false)
                .build();

        question.setChoices(List.of(c1, c2));
        questionRepository.save(question);
    }
}

