package com.boghdady.awsqs.controller;

import com.boghdady.awsqs.dto.question.QuestionResultDto;
import com.boghdady.awsqs.dto.question.SubmitAnswerRequest;
import com.boghdady.awsqs.dto.quiz.QuestionDto;
import com.boghdady.awsqs.service.QuestionService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @GetMapping
    public List<QuestionDto> getQuestions() {
        return questionService.getQuestions();
    }

    @PostMapping("/{questionId}/submit")
    public QuestionResultDto submitQuestion(@PathVariable Long questionId,
                                            @Valid @RequestBody SubmitAnswerRequest request) {
        return questionService.evaluateAnswer(questionId, request.selectedChoiceIds());
    }
}

