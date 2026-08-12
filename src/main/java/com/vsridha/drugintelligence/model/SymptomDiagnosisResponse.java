package com.vsridha.drugintelligence.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response model for symptom-based diagnosis queries
 * Contains diagnosis, treatment recommendations, and urgency information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class SymptomDiagnosisResponse {
    
    /**
     * The symptom query from the user
     */
    private String symptomQuery;
    
    /**
     * The matched symptom description from database
     */
    private String matchedSymptom;
    
    /**
     * Possible medical conditions
     */
    private List<String> possibleConditions;
    
    /**
     * Urgency level: low, medium, high, emergency
     */
    private String urgencyLevel;
    
    /**
     * Urgency emoji for display
     */
    private String urgencyEmoji;
    
    /**
     * Recommended next steps
     */
    private String nextSteps;
    
    /**
     * Over-the-counter medication options
     */
    private List<String> otcOptions;
    
    /**
     * Prescription medication options
     */
    private List<String> prescriptionOptions;
    
    /**
     * Lifestyle and self-care recommendations
     */
    private List<String> lifestyleRecommendations;
    
    /**
     * Confidence score (0.0 to 1.0)
     */
    private double confidenceScore;
    
    /**
     * Confidence level: HIGH, MEDIUM, LOW
     */
    private String confidenceLevel;
    
    /**
     * Alternative symptom matches (if any)
     */
    private List<AlternativeMatch> alternativeMatches;
    
    /**
     * Medical disclaimer
     */
    private String medicalDisclaimer;
    
    /**
     * Search type identifier
     */
    private String searchType;
    
    /**
     * Error message (if any)
     */
    private String errorMessage;
    
    /**
     * Sources used for the diagnosis
     */
    private List<String> sources;
    
    // ========== HELPER METHODS ==========
    
    /**
     * Check if urgent medical attention is needed
     */
    public boolean requiresUrgentCare() {
        if (urgencyLevel == null) return false;
        String level = urgencyLevel.toLowerCase();
        return "high".equals(level) || "emergency".equals(level);
    }
    
    /**
     * Check if has OTC treatment options
     */
    public boolean hasOtcOptions() {
        return otcOptions != null && !otcOptions.isEmpty();
    }
    
    /**
     * Check if requires prescription
     */
    public boolean requiresPrescription() {
        return prescriptionOptions != null && !prescriptionOptions.isEmpty();
    }
    
    /**
     * Get confidence as percentage
     */
    public int getConfidencePercentage() {
        return (int) Math.round(confidenceScore * 100);
    }
    
    /**
     * Nested class for alternative matches
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown=true)
    public static class AlternativeMatch {
        private String symptom;
        private List<String> possibleConditions;
        private double confidenceScore;
        
        public int getConfidencePercentage() {
            return (int) Math.round(confidenceScore * 100);
        }
    }
}