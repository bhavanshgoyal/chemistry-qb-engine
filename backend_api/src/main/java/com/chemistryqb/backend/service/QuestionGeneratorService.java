package com.chemistryqb.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import java.util.List;

@Service
public class QuestionGeneratorService {

    private static final Logger log = LoggerFactory.getLogger(QuestionGeneratorService.class);

    private final RestTemplate restTemplate;
    private final String apiKey;

    @Autowired
    public QuestionGeneratorService(@Value("${gemini.api.key}") String apiKey) {
        this(new RestTemplate(), apiKey);
    }

    QuestionGeneratorService(RestTemplate restTemplate, String apiKey) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
    }

    public String generateBridgeQuestion(String topicA, String topicB) {
        if (topicA == null || topicA.isBlank() || topicB == null || topicB.isBlank()) {
            log.warn("Rejected bridge question request with blank topics topicA={} topicB={}", topicA, topicB);
            throw new IllegalArgumentException("Both topicA and topicB must be non-blank.");
        }

        log.info("Generating bridge question for topicA={} topicB={}", topicA, topicB);
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent?key=" + apiKey;

        String promptText = String.format("Generate a single Bloom's Level 5 (Evaluate) chemistry question that combines concepts from %s and %s based on the CBSE 2026 syllabus. Include a step-by-step explanation and output in strict JSON format.", topicA, topicB);

        Map<String, Object> requestBody = Map.of(
            "contents", List.of(
                Map.of("parts", List.of(
                    Map.of("text", promptText)
                ))
            )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            log.info("Successfully generated bridge question for topicA={} topicB={}", topicA, topicB);
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to generate bridge question for topicA={} topicB={} reason={}", topicA, topicB, e.getMessage(), e);
            return "{\"error\": \"Failed to generate question\", \"details\": \"" + e.getMessage() + "\"}";
        }
    }
}
