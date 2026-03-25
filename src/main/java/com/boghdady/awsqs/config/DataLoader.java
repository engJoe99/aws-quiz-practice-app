package com.boghdady.awsqs.config;

import com.boghdady.awsqs.domain.entity.Question;
import com.boghdady.awsqs.dto.importer.QuestionImportDto;
import com.boghdady.awsqs.mapper.QuestionMapper;
import com.boghdady.awsqs.repository.QuestionRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "app.data-loader.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;
    private final QuestionMapper questionMapper;

    @Override
    @Transactional
    public void run(String... args) {
        if (questionRepository.count() > 0) {
            log.info("Question table already contains data. Skipping startup JSON import.");
            return;
        }

        try (InputStream input = new ClassPathResource("SAA-C03_Exam_Questions.json").getInputStream()) {
            log.info("Importing questions...");

            List<QuestionImportDto> dtoList = objectMapper.readValue(input, new TypeReference<List<QuestionImportDto>>() {
            });
            Map<String, QuestionImportDto> uniqueByQuestionText = new LinkedHashMap<>();
            for (QuestionImportDto dto : dtoList) {
                if (dto.questionText() != null) {
                    uniqueByQuestionText.putIfAbsent(dto.questionText().trim(), dto);
                }
            }

            List<Question> questions = new ArrayList<>();

            for (QuestionImportDto dto : uniqueByQuestionText.values()) {
                Question question = questionMapper.toEntity(dto);
                if (question.getChoices() != null) {
                    question.getChoices().forEach(choice -> choice.setQuestion(question));
                }
                questions.add(question);
            }

            questionRepository.saveAll(questions);
            log.info("Imported {} questions successfully", questions.size());
        } catch (Exception ex) {
            // Keep app startup resilient for demo environments.
            log.error("Failed to import startup questions from JSON: {}", ex.getMessage(), ex);
        }
    }
}

