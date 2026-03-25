package com.boghdady.awsqs.controller;

import com.boghdady.awsqs.dto.quiz.QuizHistoryItemDto;
import com.boghdady.awsqs.dto.quiz.QuizResultDto;
import com.boghdady.awsqs.dto.quiz.QuizSubmitRequest;
import com.boghdady.awsqs.service.QuizService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quiz")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @PostMapping("/submit")
    public QuizResultDto submit(@Valid @RequestBody QuizSubmitRequest request, Principal principal) {
        return quizService.submitQuiz(principal.getName(), request);
    }

    @GetMapping("/history")
    public List<QuizHistoryItemDto> history(Principal principal) {
        return quizService.history(principal.getName());
    }
}

