package com.chemistryqb.backend.controller;

import com.chemistryqb.backend.dto.RemediationDTO;
import com.chemistryqb.backend.service.ProficiencyAnalysisService;
import com.chemistryqb.backend.service.QuestionGeneratorService;
import com.chemistryqb.backend.service.RemediationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DiagnosticController.class)
class DiagnosticControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuestionGeneratorService questionGeneratorService;

    @MockitoBean
    private ProficiencyAnalysisService proficiencyService;

    @MockitoBean
    private RemediationService remediationService;

    @Test
    void shouldReturn200AndJsonForBridgeGeneration() throws Exception {
        when(questionGeneratorService.generateBridgeQuestion("Solutions", "Electrochemistry"))
                .thenReturn("{\"question\":\"Bridge question\"}");

        mockMvc.perform(get("/api/generate-bridge")
                        .param("t1", "Solutions")
                        .param("t2", "Electrochemistry"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.question").value("Bridge question"));
    }

    @Test
    void shouldReturn400WhenBridgeTopicsAreInvalid() throws Exception {
        when(questionGeneratorService.generateBridgeQuestion("", "Electrochemistry"))
                .thenThrow(new IllegalArgumentException("Both topicA and topicB must be non-blank."));

        mockMvc.perform(get("/api/generate-bridge")
                        .param("t1", "")
                        .param("t2", "Electrochemistry"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Both topicA and topicB must be non-blank."));
    }

    @Test
    void shouldReturn200AndRecommendationWhenSubmittingAnswer() throws Exception {
        when(proficiencyService.determineNextAction(4, true, "Nernst Equation"))
                .thenReturn("Great job! Ready for a Level 5 challenge in Nernst Equation.");

        mockMvc.perform(post("/api/generate-bridge/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isCorrect\":true,\"bloomLevel\":4,\"topic\":\"Nernst Equation\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.recommendedAction")
                        .value("Great job! Ready for a Level 5 challenge in Nernst Equation."));
    }

    @Test
    void shouldReturn200AndRemediationOnSaveProgress() throws Exception {
        when(remediationService.getRemediation(anyList()))
                .thenReturn(new RemediationDTO("Great job! Keep up the good work.", null));

        mockMvc.perform(post("/api/generate-bridge/progress/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"questionId\":1,\"isCorrect\":true,\"isSkipped\":false,\"confidenceLevel\":5}]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Great job! Keep up the good work."));
    }
}
