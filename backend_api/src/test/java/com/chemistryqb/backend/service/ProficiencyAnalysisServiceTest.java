package com.chemistryqb.backend.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProficiencyAnalysisServiceTest {

    private final ProficiencyAnalysisService proficiencyService = new ProficiencyAnalysisService();

    @Test
    void shouldCalculateMasteryScoreAcrossFoundationIntermediateAndHigh() {
        assertEquals("Foundation Level", proficiencyService.calculateMasteryScore(0.0));
        assertEquals("Foundation Level", proficiencyService.calculateMasteryScore(2.99));
        assertEquals("Intermediate", proficiencyService.calculateMasteryScore(3.0));
        assertEquals("Intermediate", proficiencyService.calculateMasteryScore(3.99));
        assertEquals("High", proficiencyService.calculateMasteryScore(4.0));
        assertEquals("High", proficiencyService.calculateMasteryScore(6.0));
    }

    @Test
    void shouldRejectNegativeOrNaNMasteryInput() {
        assertThrows(IllegalArgumentException.class,
                () -> proficiencyService.calculateMasteryScore(-0.5));
        assertThrows(IllegalArgumentException.class,
                () -> proficiencyService.calculateMasteryScore(Double.NaN));
    }

    @Test
    void shouldRecommendRebuildOrReviewWhenAttemptIsIncorrect() {
        assertEquals(
                "Try a Level 3 question in Electrochemistry to rebuild foundations.",
                proficiencyService.determineNextAction(5, false, "Electrochemistry")
        );
        assertEquals(
                "Review the core concepts for Solutions before attempting again.",
                proficiencyService.determineNextAction(2, false, "Solutions")
        );
    }

    @Test
    void shouldAdvanceLevelOrConfirmMasteryWhenAttemptIsCorrect() {
        assertEquals(
                "Great job! Ready for a Level 4 challenge in Chemical Kinetics.",
                proficiencyService.determineNextAction(3, true, "Chemical Kinetics")
        );
        assertEquals(
                "Excellent! You have mastered this topic.",
                proficiencyService.determineNextAction(6, true, "Coordination Compounds")
        );
    }
}
