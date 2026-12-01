package com.chemistryqb.backend.controller;

import com.chemistryqb.backend.model.Question;
import com.chemistryqb.backend.repository.QuestionRepository;
import com.chemistryqb.backend.service.IngestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(QuestionController.class)
class QuestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuestionRepository questionRepository;

    @MockitoBean
    private IngestionService ingestionService;

    @Test
    void shouldReturn200AndQuestionList() throws Exception {
        Question q1 = new Question();
        q1.setId(1L);
        q1.setChapter("Solutions");
        q1.setTopic("Concentration");
        q1.setBloomLevel(3);
        q1.setQuestionText("Calculate molarity of 5 g NaOH in 450 mL.");

        Question q2 = new Question();
        q2.setId(2L);
        q2.setChapter("Electrochemistry");
        q2.setTopic("Nernst Equation");
        q2.setBloomLevel(5);
        q2.setQuestionText("Evaluate cell potential on dilution.");

        when(questionRepository.findAll()).thenReturn(List.of(q1, q2));

        mockMvc.perform(get("/api/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].chapter").value("Solutions"))
                .andExpect(jsonPath("$[1].bloomLevel").value(5));
    }

    @Test
    void shouldReturn404WhenQuestionDoesNotExist() throws Exception {
        when(questionRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/questions/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn202WithJobIdOnUpload() throws Exception {
        when(ingestionService.startIngestion(any())).thenReturn("job-123");

        MockMultipartFile file = new MockMultipartFile(
                "files", "notes.txt", "text/plain", "Raoult's Law notes".getBytes());

        mockMvc.perform(multipart("/api/questions/upload").file(file))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.jobId").value("job-123"));
    }

    @Test
    void shouldReturn400WhenUploadHasNoFilesPart() throws Exception {
        mockMvc.perform(multipart("/api/questions/upload"))
                .andExpect(status().isBadRequest());
    }
}
