package com.boghdady.awsqs;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.boghdady.awsqs.domain.entity.Choice;
import com.boghdady.awsqs.domain.entity.Question;
import com.boghdady.awsqs.dto.question.QuestionResultDto;
import com.boghdady.awsqs.exception.BadRequestException;
import com.boghdady.awsqs.repository.QuestionRepository;
import com.boghdady.awsqs.service.QuestionService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class QuestionServiceEvaluationTest {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuestionService questionService;

    private Long questionId;
    private Long correctA;
    private Long correctB;
    private Long wrong;

    @BeforeEach
    void setup() {
        questionRepository.deleteAll();

        Question question = Question.builder()
                .text("Choose two managed database engines")
                .build();

        Choice choice1 = Choice.builder().question(question).text("Amazon RDS").correct(true).build();
        Choice choice2 = Choice.builder().question(question).text("Amazon DynamoDB").correct(true).build();
        Choice choice3 = Choice.builder().question(question).text("Amazon EC2").correct(false).build();

        question.setChoices(List.of(choice1, choice2, choice3));

        Question saved = questionRepository.save(question);
        questionId = saved.getId();
        correctA = saved.getChoices().get(0).getId();
        correctB = saved.getChoices().get(1).getId();
        wrong = saved.getChoices().get(2).getId();
    }

    @Test
    void shouldReturnCorrectWhenSelectedSetMatchesExactly() {
        QuestionResultDto result = questionService.evaluateAnswer(questionId, List.of(correctA, correctB));
        assertTrue(result.correct());
    }

    @Test
    void shouldReturnFalseWhenSelectionIsPartial() {
        QuestionResultDto result = questionService.evaluateAnswer(questionId, List.of(correctA));
        assertFalse(result.correct());
    }

    @Test
    void shouldRejectChoiceOutsideQuestion() {
        assertThrows(BadRequestException.class,
                () -> questionService.evaluateAnswer(questionId, List.of(999999L)));
    }

    @Test
    void shouldReturnFalseWhenIncludesWrongChoice() {
        QuestionResultDto result = questionService.evaluateAnswer(questionId, List.of(correctA, wrong));
        assertFalse(result.correct());
    }
}

