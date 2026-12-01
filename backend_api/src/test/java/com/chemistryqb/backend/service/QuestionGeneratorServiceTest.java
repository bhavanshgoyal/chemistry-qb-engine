package com.chemistryqb.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuestionGeneratorServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private QuestionGeneratorService questionGeneratorService;

    @BeforeEach
    void setUp() {
        questionGeneratorService = new QuestionGeneratorService(restTemplate, "test-api-key");
    }

    @Test
    void shouldGenerateBridgeQuestionForValidTopics() {
        String expectedBody = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Sample bridge question\"}]}}]}";
        when(restTemplate.postForEntity(anyString(), any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.ok(expectedBody));

        String result = questionGeneratorService.generateBridgeQuestion("Electrochemistry", "Solutions");

        assertEquals(expectedBody, result);
        verify(restTemplate, times(1)).postForEntity(
                contains("key=test-api-key"),
                any(HttpEntity.class),
                eq(String.class)
        );
    }

    @Test
    void shouldReturnErrorJsonWhenGeminiApiCallFails() {
        when(restTemplate.postForEntity(anyString(), any(HttpEntity.class), eq(String.class)))
                .thenThrow(new RestClientException("Upstream timeout"));

        String result = questionGeneratorService.generateBridgeQuestion("Chemical Kinetics", "Thermodynamics");

        assertTrue(result.contains("Failed to generate question"));
        assertTrue(result.contains("Upstream timeout"));
    }

    @Test
    void shouldRejectBlankOrNullTopics() {
        assertThrows(IllegalArgumentException.class,
                () -> questionGeneratorService.generateBridgeQuestion("", "Solutions"));
        assertThrows(IllegalArgumentException.class,
                () -> questionGeneratorService.generateBridgeQuestion("Solutions", "   "));
        assertThrows(IllegalArgumentException.class,
                () -> questionGeneratorService.generateBridgeQuestion(null, "Biomolecules"));

        verifyNoInteractions(restTemplate);
    }
}
