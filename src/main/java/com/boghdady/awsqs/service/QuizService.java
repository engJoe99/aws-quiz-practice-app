package com.boghdady.awsqs.service;

import com.boghdady.awsqs.domain.entity.Choice;
import com.boghdady.awsqs.domain.entity.Question;
import com.boghdady.awsqs.domain.entity.QuizAttempt;
import com.boghdady.awsqs.domain.entity.User;
import com.boghdady.awsqs.domain.entity.UserAnswer;
import com.boghdady.awsqs.dto.quiz.AnswerSubmissionDto;
import com.boghdady.awsqs.dto.quiz.QuestionResultDto;
import com.boghdady.awsqs.dto.quiz.QuizHistoryItemDto;
import com.boghdady.awsqs.dto.quiz.QuizResultDto;
import com.boghdady.awsqs.dto.quiz.QuizSubmitRequest;
import com.boghdady.awsqs.exception.BadRequestException;
import com.boghdady.awsqs.exception.ResourceNotFoundException;
import com.boghdady.awsqs.mapper.QuizHistoryMapper;
import com.boghdady.awsqs.repository.QuestionRepository;
import com.boghdady.awsqs.repository.QuizAttemptRepository;
import com.boghdady.awsqs.repository.UserRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizHistoryMapper quizHistoryMapper;

    @Transactional
    public QuizResultDto submitQuiz(String username, QuizSubmitRequest request) {
        if (request.answers() == null || request.answers().isEmpty()) {
            throw new BadRequestException("Answers payload must not be empty");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Map<Long, Question> questionsById = new HashMap<>();
        for (Question question : questionRepository.findAll()) {
            questionsById.put(question.getId(), question);
        }

        int score = 0;
        List<UserAnswer> userAnswers = new ArrayList<>();
        List<QuestionResultDto> details = new ArrayList<>();

        QuizAttempt attempt = QuizAttempt.builder()
                .user(user)
                .submittedAt(Instant.now())
                .build();

        for (AnswerSubmissionDto answerSubmission : request.answers()) {
            Question question = questionsById.get(answerSubmission.questionId());
            if (question == null) {
                throw new BadRequestException("Invalid question id: " + answerSubmission.questionId());
            }

            Choice selectedChoice = question.getChoices().stream()
                    .filter(choice -> choice.getId().equals(answerSubmission.selectedChoiceId()))
                    .findFirst()
                    .orElseThrow(() -> new BadRequestException("Invalid selected choice for question id: " + question.getId()));

            boolean isCorrect = selectedChoice.isCorrect();
            if (isCorrect) {
                score++;
            }

            // Find *a* correct choice to show in the result DTO.
            // If the user's choice is correct, show that.
            // If incorrect, show the first correct choice found.
            Choice correctChoiceToShow = isCorrect ? selectedChoice : question.getChoices().stream()
                    .filter(Choice::isCorrect)
                    .findFirst()
                    .orElseThrow(() -> new BadRequestException("Question has no correct choice: " + question.getId()));

            UserAnswer userAnswer = UserAnswer.builder()
                    .attempt(attempt)
                    .question(question)
                    .selectedChoice(selectedChoice)
                    .correct(isCorrect)
                    .build();
            userAnswers.add(userAnswer);

            details.add(new QuestionResultDto(
                    question.getId(),
                    question.getText(),
                    selectedChoice.getId(),
                    selectedChoice.getText(),
                    correctChoiceToShow.getId(),
                    correctChoiceToShow.getText(),
                    isCorrect
            ));
        }

        int total = request.answers().size();
        double percentage = total == 0 ? 0D : ((double) score / total) * 100D;

        attempt.setAnswers(userAnswers);
        attempt.setScore(score);
        attempt.setTotalQuestions(total);
        attempt.setPercentage(Math.round(percentage * 100.0) / 100.0);

        QuizAttempt savedAttempt = quizAttemptRepository.save(attempt);

        return new QuizResultDto(
                savedAttempt.getId(),
                savedAttempt.getScore(),
                savedAttempt.getTotalQuestions(),
                savedAttempt.getPercentage(),
                savedAttempt.getSubmittedAt(),
                details
        );
    }

    @Transactional(readOnly = true)
    public List<QuizHistoryItemDto> history(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return quizHistoryMapper.toDto(quizAttemptRepository.findByUserIdOrderBySubmittedAtDesc(user.getId()));
    }
}

