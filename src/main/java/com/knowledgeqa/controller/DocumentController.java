package com.knowledgeqa.controller;

import com.knowledgeqa.model.DocumentInfo;
import com.knowledgeqa.service.DocumentStorageService;
import com.knowledgeqa.service.QaService;
import com.knowledgeqa.model.AnswerResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class DocumentController {

    private final DocumentStorageService documentStorage;
    private final QaService qaService;

    public DocumentController(DocumentStorageService documentStorage, QaService qaService) {
        this.documentStorage = documentStorage;
        this.qaService = qaService;
    }

    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentInfo> upload(@RequestParam("file") MultipartFile file) {
        try {
            DocumentInfo info = documentStorage.save(file);
            return ResponseEntity.ok(info);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/documents")
    public ResponseEntity<List<DocumentInfo>> list() {
        try {
            return ResponseEntity.ok(documentStorage.listAll());
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        try {
            documentStorage.delete(id);
            return ResponseEntity.noContent().build();
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/ask")
    public ResponseEntity<AnswerResponse> ask(@RequestBody Map<String, String> body) {
        String question = body != null ? body.get("question") : null;
        try {
            Map<String, String> contents = documentStorage.getAllContents();
            AnswerResponse response = qaService.answer(question, contents);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
