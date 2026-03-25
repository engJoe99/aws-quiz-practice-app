package com.boghdady.awsqs.config;

import com.boghdady.awsqs.service.QuestionImportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class StartupImportConfig {

    private final QuestionImportService questionImportService;

    @Bean
    public CommandLineRunner seedQuestionsRunner(
            @Value("${app.quiz.seed-on-startup:false}") boolean seedOnStartup,
            @Value("classpath:sample-questions.md") Resource sampleQuestionsResource) {
        return args -> {
            if (!seedOnStartup) {
                return;
            }
            var result = questionImportService.importFromResource(sampleQuestionsResource);
            log.info("Question seed completed: inserted={}, skipped={}", result.inserted(), result.skipped());
        };
    }
}
