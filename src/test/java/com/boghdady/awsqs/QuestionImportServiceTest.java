package com.boghdady.awsqs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.boghdady.awsqs.dto.quiz.ImportResultDto;
import com.boghdady.awsqs.exception.BadRequestException;
import com.boghdady.awsqs.repository.QuestionRepository;
import com.boghdady.awsqs.service.QuestionImportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;

@SpringBootTest
class QuestionImportServiceTest {

    @Autowired
    private QuestionImportService questionImportService;

    @Autowired
    private QuestionRepository questionRepository;

    @BeforeEach
    void cleanUp() {
        questionRepository.deleteAll();
    }

    @Test
    void shouldImportMarkdownQuestionsAndSkipDuplicates() {
        ClassPathResource resource = new ClassPathResource("sample-questions.md");

        ImportResultDto firstRun = questionImportService.importFromResource(resource);
        ImportResultDto secondRun = questionImportService.importFromResource(resource);

        assertTrue(firstRun.inserted() > 0);
        assertEquals(0, firstRun.skipped());
        assertEquals(0, secondRun.inserted());
        assertEquals(firstRun.inserted(), secondRun.skipped());
    }

    @Test
    void shouldRejectEmptyMultipartFile() {
        MockMultipartFile empty = new MockMultipartFile("file", "questions.md", "text/markdown", new byte[0]);

        assertThrows(BadRequestException.class, () -> questionImportService.importFromMarkdown(empty));
    }

    @Test
    void shouldRejectNonMarkdownExtension() {
        MockMultipartFile notMarkdown = new MockMultipartFile(
                "file",
                "questions.txt",
                "text/plain",
                "sample".getBytes()
        );

        assertThrows(BadRequestException.class, () -> questionImportService.importFromMarkdown(notMarkdown));
    }

    @Test
    void shouldImportJsonQuestions() {
        String jsonContent = """
            [
              {
                "questionText": "What is unit testing?",
                "choices": [
                  { "text": "Testing individual units", "isCorrect": true },
                  { "text": "Testing whole system", "isCorrect": false }
                ]
              }
            ]
            """;
        MockMultipartFile jsonFile = new MockMultipartFile(
                "file",
                "questions.json",
                "application/json",
                jsonContent.getBytes()
        );

        ImportResultDto result = questionImportService.importFromJson(jsonFile);

        assertEquals(1, result.inserted());
        assertEquals(0, result.skipped());
        assertTrue(questionRepository.count() > 0);
    }
}

