package com.boghdady.awsqs.service;

import com.boghdady.awsqs.domain.entity.Choice;
import com.boghdady.awsqs.domain.entity.Question;
import com.boghdady.awsqs.dto.importer.QuestionImportDto;
import com.boghdady.awsqs.dto.quiz.ImportResultDto;
import com.boghdady.awsqs.exception.BadRequestException;
import com.boghdady.awsqs.mapper.QuestionMapper;
import com.boghdady.awsqs.repository.QuestionRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class QuestionImportService {

    private static final int MAX_QUESTION_TEXT_LENGTH = 1000;
    private static final int MAX_CHOICE_TEXT_LENGTH = 500;

    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;
    private final QuestionMapper questionMapper;

    @Value("${app.quiz.display-id.offset:1}")
    private long displayIdOffset;

    @Transactional
    public ImportResultDto importFromMarkdown(MultipartFile file) {
        validateFile(file, ".md");
        try {
            return saveQuestions(parseMarkdown(file.getInputStream()));
        } catch (IOException ex) {
            throw new BadRequestException("Failed to read markdown file");
        }
    }

    @Transactional
    public ImportResultDto importFromJson(MultipartFile file) {
        validateFile(file, ".json");
        try {
            return saveQuestions(parseJson(file.getInputStream()));
        } catch (IOException ex) {
            throw new BadRequestException("Failed to read JSON file");
        }
    }

    @Transactional
    public ImportResultDto importFromResource(Resource resource) {
        try (InputStream inputStream = resource.getInputStream()) {
            // Assuming resource is markdown for compatibility with startup seeder
            return saveQuestions(parseMarkdown(inputStream));
        } catch (IOException ex) {
            throw new BadRequestException("Failed to read resource");
        }
    }

    private void validateFile(MultipartFile file, String extension) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please upload a non-empty file");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(extension)) {
            throw new BadRequestException("Only " + extension + " files are supported");
        }
    }

    private ImportResultDto saveQuestions(List<Question> questions) {
        if (questions.isEmpty()) {
            throw new BadRequestException("No questions were found in the uploaded file");
        }

        applyDisplayIdFallbackOnce(questions);

        int inserted = 0;
        int skipped = 0;

        for (Question question : questions) {
            validateQuestionConstraints(question);

            if (question.getDisplayId() != null && questionRepository.existsByDisplayId(question.getDisplayId())) {
                skipped++;
                continue;
            }

            if (questionRepository.existsByText(question.getText())) {
                skipped++;
                continue;
            }

            questionRepository.save(question);
            inserted++;
        }

        return new ImportResultDto(inserted, skipped);
    }

    private void applyDisplayIdFallbackOnce(List<Question> questions) {
        long fallbackDisplayId = 1;
        for (Question question : questions) {
            if (question.getDisplayId() == null) {
                question.setDisplayId(fallbackDisplayId);
            }
            fallbackDisplayId++;
        }
    }

    private void validateQuestionConstraints(Question question) {
        if (question.getDisplayId() != null && question.getDisplayId() <= 0) {
            throw new BadRequestException("Question id must be a positive number");
        }
        if (question.getText() == null || question.getText().isBlank()) {
            throw new BadRequestException("Question text cannot be blank");
        }
        if (question.getText().length() > MAX_QUESTION_TEXT_LENGTH) {
            throw new BadRequestException("Question text exceeds " + MAX_QUESTION_TEXT_LENGTH + " characters: " + question.getText());
        }
        if (question.getChoices() == null || question.getChoices().size() < 2) {
            throw new BadRequestException("Each question needs at least two choices");
        }
        
        long correctCount = question.getChoices().stream().filter(Choice::isCorrect).count();
        if (correctCount < 1) {
            throw new BadRequestException("Question must have at least one correct answer: " + question.getText());
        }

        for (Choice choice : question.getChoices()) {
            if (choice.getText() == null || choice.getText().isBlank()) {
                throw new BadRequestException("Choice text cannot be blank for question: " + question.getText());
            }
            if (choice.getText().length() > MAX_CHOICE_TEXT_LENGTH) {
                throw new BadRequestException("Choice text exceeds " + MAX_CHOICE_TEXT_LENGTH + " characters for question: " + question.getText());
            }
        }
    }

    private List<Question> parseJson(InputStream inputStream) {
        try {
            List<QuestionImportDto> dtos = objectMapper.readValue(inputStream, new TypeReference<>() {});
            List<Question> questions = new ArrayList<>();
            for (QuestionImportDto dto : dtos) {
                Question question = questionMapper.toEntity(dto);
                if (dto.id() != null) {
                    question.setDisplayId(dto.id() + displayIdOffset);
                }
                if (question.getChoices() != null) {
                    question.getChoices().forEach(choice -> choice.setQuestion(question));
                }
                questions.add(question);
            }
            return questions;
        } catch (IOException e) {
            throw new BadRequestException("Invalid JSON format");
        }
    }

    private List<Question> parseMarkdown(InputStream inputStream) {
        List<MarkdownQuestion> rawQuestions = parseMarkdownStructure(inputStream);
        return convertMarkdownQuestions(rawQuestions);
    }

    private List<Question> convertMarkdownQuestions(List<MarkdownQuestion> rawQuestions) {
        List<Question> questions = new ArrayList<>();
        for (MarkdownQuestion raw : rawQuestions) {
            Question question = Question.builder()
                    .text(raw.text())
                    .build();

            List<Choice> choices = new ArrayList<>();
            for (Map.Entry<String, String> entry : raw.choices().entrySet()) {
                choices.add(Choice.builder()
                        .question(question)
                        .text(entry.getValue())
                        .correct(entry.getKey().equalsIgnoreCase(raw.correctOption()))
                        .build());
            }
            question.setChoices(choices);
            questions.add(question);
        }
        return questions;
    }

    private List<MarkdownQuestion> parseMarkdownStructure(InputStream inputStream) {
        List<MarkdownQuestion> questions = new ArrayList<>();

        String currentQuestionText = null;
        Map<String, String> currentChoices = new LinkedHashMap<>();
        String currentAnswer = null;

        Mode mode = Mode.NONE;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isBlank()) {
                    continue;
                }

                if (trimmed.startsWith("### ")) {
                    continue;
                }

                if (trimmed.equals("---")) {
                    if (currentQuestionText != null) {
                        questions.add(new MarkdownQuestion(currentQuestionText, currentChoices, currentAnswer));
                    }
                    currentQuestionText = null;
                    currentChoices = new LinkedHashMap<>();
                    currentAnswer = null;
                    mode = Mode.NONE;
                    continue;
                }

                if (trimmed.startsWith("**Question:**")) {
                    mode = Mode.QUESTION;
                    continue;
                }

                if (trimmed.startsWith("**Choices:**")) {
                    mode = Mode.CHOICES;
                    continue;
                }

                if (trimmed.startsWith("**Answer:**")) {
                    mode = Mode.ANSWER;
                    continue;
                }

                switch (mode) {
                    case QUESTION -> currentQuestionText = trimmed;
                    case CHOICES -> {
                        if (!trimmed.startsWith("- ")) {
                            throw new BadRequestException("Invalid choice line: " + trimmed);
                        }
                        String withoutDash = trimmed.substring(2).trim();
                        int dotIndex = withoutDash.indexOf('.');
                        if (dotIndex <= 0) {
                            throw new BadRequestException("Invalid choice format: " + trimmed);
                        }
                        String key = withoutDash.substring(0, dotIndex).trim().toUpperCase(Locale.ROOT);
                        String value = withoutDash.substring(dotIndex + 1).trim();
                        currentChoices.put(key, value);
                    }
                    case ANSWER -> currentAnswer = trimmed.toUpperCase(Locale.ROOT);
                    default -> {
                    }
                }
            }
        } catch (IOException ex) {
            throw new BadRequestException("Could not parse markdown");
        }

        if (currentQuestionText != null) {
            questions.add(new MarkdownQuestion(currentQuestionText, currentChoices, currentAnswer));
        }

        for (MarkdownQuestion question : questions) {
            if (question.text() == null || question.text().isBlank()) {
                throw new BadRequestException("Question text cannot be blank");
            }
            if (question.choices().size() < 2) {
                throw new BadRequestException("Each question needs at least two choices");
            }
            if (question.correctOption() == null || !question.choices().containsKey(question.correctOption())) {
                throw new BadRequestException("Answer must match an existing choice for question: " + question.text());
            }
        }

        return questions;
    }

    private enum Mode {
        NONE,
        QUESTION,
        CHOICES,
        ANSWER
    }

    private record MarkdownQuestion(String text, Map<String, String> choices, String correctOption) {
    }
}

