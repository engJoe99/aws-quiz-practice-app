package com.boghdady.awsqs.controller;

import com.boghdady.awsqs.dto.quiz.ImportResultDto;
import com.boghdady.awsqs.service.QuestionImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final QuestionImportService questionImportService;

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ImportResultDto importQuestionsMarkdown(@RequestParam("file") MultipartFile file) {
        return questionImportService.importFromMarkdown(file);
    }

    @PostMapping(value = "/import-json", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ImportResultDto importQuestionsJson(@RequestParam("file") MultipartFile file) {
        return questionImportService.importFromJson(file);
    }
}
