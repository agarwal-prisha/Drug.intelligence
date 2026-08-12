package com.vsridha.drugintelligence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Model for RAG-generated symptom diagnosis information
 * Contains comprehensive diagnosis and treatment recommendations
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RAGSymptomInfo {
    
    /**
     * The matched symptom description from database
     */
    private String matchedSymptom;
    
    /**
     * Possible medical conditions related to the symptom
     */
    private String possibleConditions;
    
    /**
     * Urgency level (low, medium, high, emergency)
     */
    private String urgencyLevel;
    
    /**
     * Recommended next steps for the patient
     */
    private String nextSteps;
    
    /**
     * Over-the-counter treatment options
     */
    private String otcTreatmentOptions;
    
    /**
     * Prescription medication options
     */
    private String prescriptionOptions;
    
    /**
     * Lifestyle and self-care recommendations
     */
    private String lifestyleRecommendations;
    
    /**
     * Warning signs - when to seek immediate medical care
     */
    private String whenToSeekCare;
    
    /**
     * Medical disclaimer
     */
    private String medicalDisclaimer;
    
    /**
     * Check if urgent medical attention is needed
     */
    public boolean isUrgent() {
        if (urgencyLevel == null) return false;
        String level = urgencyLevel.toLowerCase();
        return level.contains("high") || level.contains("emergency");
    }
    
    /**
     * Get urgency emoji based on level
     */
    public String getUrgencyEmoji() {
        if (urgencyLevel == null) return "ℹ️";
        
        String level = urgencyLevel.toLowerCase();
        if (level.contains("emergency")) return "🚨";
        if (level.contains("high")) return "⚠️";
        if (level.contains("medium")) return "⚡";
        if (level.contains("low")) return "ℹ️";
        
        return "ℹ️";
    }
    
    /**
     * Check if response has complete information
     */
    public boolean isComplete() {
        return matchedSymptom != null && !matchedSymptom.isEmpty()
            && possibleConditions != null && !possibleConditions.isEmpty()
            && nextSteps != null && !nextSteps.isEmpty();
    }
}
