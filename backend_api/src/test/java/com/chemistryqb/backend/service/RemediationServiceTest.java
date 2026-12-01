package com.chemistryqb.backend.service;

import com.chemistryqb.backend.dto.RemediationDTO;
import com.chemistryqb.backend.model.Question;
import com.chemistryqb.backend.model.QuestionAttempt;
import com.chemistryqb.backend.repository.QuestionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemediationServiceTest {

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private RemediationService remediationService;

    @Test
    void shouldHandleEmptyAndNullAttemptHistory() {
        RemediationDTO emptyResult = remediationService.getRemediation(List.of());
        RemediationDTO nullResult = remediationService.getRemediation(null);

        assertEquals("No attempts recorded.", emptyResult.getMessage());
        assertNull(emptyResult.getVideoUrl());
        assertEquals("No attempts recorded.", nullResult.getMessage());
        verifyNoInteractions(questionRepository);
    }

    @Test
    void shouldReturnVideoRecommendationWhenQuestionIsSkipped() {
        Question question = new Question();
        question.setId(10L);
        question.setTopic("Nernst Equation");
        question.setVideoUrl("https://www.youtube.com/watch?v=jousNNceCXs");
        when(questionRepository.findById(10L)).thenReturn(Optional.of(question));

        QuestionAttempt skipped = new QuestionAttempt();
        skipped.setQuestionId(10L);
        skipped.setIsSkipped(true);
        skipped.setIsCorrect(false);
        skipped.setConfidenceLevel(2);

        RemediationDTO result = remediationService.getRemediation(List.of(skipped));

        assertTrue(result.getMessage().contains("Nernst Equation"));
        assertEquals("https://www.youtube.com/watch?v=jousNNceCXs", result.getVideoUrl());
        verify(questionRepository, times(1)).findById(10L);
    }

    @Test
    void shouldRecommendChapterOverviewWhenAverageConfidenceIsLow() {
        QuestionAttempt lowConfidence = new QuestionAttempt();
        lowConfidence.setQuestionId(1L);
        lowConfidence.setIsSkipped(false);
        lowConfidence.setIsCorrect(true);
        lowConfidence.setConfidenceLevel(1);

        RemediationDTO result = remediationService.getRemediation(List.of(lowConfidence));

        assertTrue(result.getMessage().contains("Chapter Overview"));
        assertNull(result.getVideoUrl());
    }

    @Test
    void shouldDetectWorstTopicWhenScoreIsBelowFortyPercent() {
        Question q1 = new Question();
        q1.setId(1L);
        q1.setTopic("Order of Reaction");

        Question q2 = new Question();
        q2.setId(2L);
        q2.setTopic("Molarity");

        when(questionRepository.findById(1L)).thenReturn(Optional.of(q1));
        when(questionRepository.findById(2L)).thenReturn(Optional.of(q2));

        QuestionAttempt wrong1 = new QuestionAttempt(null, "stu_1", 1L, false, false, 4, 30, null);
        QuestionAttempt wrong2 = new QuestionAttempt(null, "stu_1", 1L, false, false, 4, 25, null);
        QuestionAttempt wrong3 = new QuestionAttempt(null, "stu_1", 2L, false, false, 4, 20, null);
        QuestionAttempt right1 = new QuestionAttempt(null, "stu_1", 2L, true, false, 4, 15, null);

        RemediationDTO result = remediationService.getRemediation(List.of(wrong1, wrong2, wrong3, right1));

        assertTrue(result.getMessage().contains("below 40%"));
        assertTrue(result.getMessage().contains("Order of Reaction"));
        assertNull(result.getVideoUrl());
    }

    @Test
    void shouldReturnPositiveFeedbackWhenPerformanceIsStrong() {
        QuestionAttempt right1 = new QuestionAttempt(null, "stu_1", 1L, true, false, 5, 20, null);
        QuestionAttempt right2 = new QuestionAttempt(null, "stu_1", 2L, true, false, 4, 25, null);

        RemediationDTO result = remediationService.getRemediation(List.of(right1, right2));

        assertEquals("Great job! Keep up the good work.", result.getMessage());
        assertNull(result.getVideoUrl());
        verifyNoInteractions(questionRepository);
    }
}
