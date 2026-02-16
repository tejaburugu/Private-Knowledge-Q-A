package com.knowledgeqa.controller;

import com.knowledgeqa.model.AnswerResponse;
import com.knowledgeqa.service.DocumentStorageService;
import com.knowledgeqa.service.QaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DocumentController.class)
class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DocumentStorageService documentStorage;

    @MockBean
    private QaService qaService;

    @Test
    void listDocumentsReturnsOk() throws Exception {
        when(documentStorage.listAll()).thenReturn(List.of());
        mockMvc.perform(get("/api/documents"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json("[]"));
    }

    @Test
    void askReturnsAnswerAndSources() throws Exception {
        when(documentStorage.getAllContents()).thenReturn(Map.of());
        when(qaService.answer(any(), anyMap())).thenReturn(
                new AnswerResponse("Test answer", List.of())
        );
        mockMvc.perform(post("/api/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"What is X?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("Test answer"))
                .andExpect(jsonPath("$.sources").isArray());
    }
}
