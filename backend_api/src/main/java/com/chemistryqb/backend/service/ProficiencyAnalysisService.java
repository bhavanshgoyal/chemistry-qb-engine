package com.chemistryqb.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ProficiencyAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(ProficiencyAnalysisService.class);

    public String calculateMasteryScore(double averageCorrectBloomLevel) {
        if (Double.isNaN(averageCorrectBloomLevel) || averageCorrectBloomLevel < 0) {
            log.warn("Invalid averageCorrectBloomLevel={} supplied to calculateMasteryScore", averageCorrectBloomLevel);
            throw new IllegalArgumentException("averageCorrectBloomLevel must be non-negative.");
        }

        String mastery;
        if (averageCorrectBloomLevel >= 4.0) {
            mastery = "High";
        } else if (averageCorrectBloomLevel >= 3.0) {
            mastery = "Intermediate";
        } else {
            mastery = "Foundation Level";
        }
        log.debug("Calculated mastery={} for averageCorrectBloomLevel={}", mastery, averageCorrectBloomLevel);
        return mastery;
    }

    public String determineNextAction(int attemptedBloomLevel, boolean isCorrect, String topic) {
        String safeTopic = (topic == null || topic.isBlank()) ? "General" : topic;
        log.info("Determining next action for topic={} bloomLevel={} isCorrect={}", safeTopic, attemptedBloomLevel, isCorrect);
        if (!isCorrect && attemptedBloomLevel >= 5) {
            return "Try a Level 3 question in " + safeTopic + " to rebuild foundations.";
        } else if (!isCorrect) {
            return "Review the core concepts for " + safeTopic + " before attempting again.";
        } else if (isCorrect && attemptedBloomLevel < 6) {
            return "Great job! Ready for a Level " + (attemptedBloomLevel + 1) + " challenge in " + safeTopic + ".";
        }
        return "Excellent! You have mastered this topic.";
    }
}
