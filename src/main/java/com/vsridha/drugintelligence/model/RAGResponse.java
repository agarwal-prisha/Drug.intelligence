package com.vsridha.drugintelligence.model;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * RAG Response model supporting both DrugInfo and SymptomDrug queries
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RAGResponse {
    
    /**
     * Raw response text (optional, for backward compatibility)
     */
    private String response;
    
    /**
     * Structured drug information (for DrugInfo queries)
     */
    private RAGDrugInfo ragDrugInfo;
    
    /**
     * Structured symptom information (for SymptomDrug queries)
     */
    private RAGSymptomInfo ragSymptomInfo;
    
    /**
     * Source attributions
     */
    private Set<SourceAttribution> sources;
    
    /**
     * Confidence score (0.0 to 1.0)
     */
    private Double confidenceScore;
    
    /**
     * The original user query
     */
    private String queryUsed;
    
    /**
     * The context used for generation
     */
    private String contextUsed;
    
    /**
     * Response type identifier
     */
    private String responseType;
    
    // ========== HELPER METHODS ==========
    
    /**
     * Check if this is a drug info response
     */
    public boolean isDrugInfoResponse() {
        return ragDrugInfo != null;
    }
    
    /**
     * Check if this is a symptom diagnosis response
     */
    public boolean isSymptomDiagnosisResponse() {
        return ragSymptomInfo != null;
    }
    
    /**
     * Get confidence as percentage
     */
    public int getConfidencePercentage() {
        if (confidenceScore == null) return 0;
        return (int) Math.round(confidenceScore * 100);
    }
    
    /**
     * Check if response has high confidence
     */
    public boolean hasHighConfidence() {
        return confidenceScore != null && confidenceScore >= 0.70;
    }
    
    /**
     * Check if response has medium confidence
     */
    public boolean hasMediumConfidence() {
        return confidenceScore != null && confidenceScore >= 0.55 && confidenceScore < 0.70;
    }
    
    /**
     * Check if response has low confidence
     */
    public boolean hasLowConfidence() {
        return confidenceScore != null && confidenceScore < 0.55;
    }
    
    /**
     * Get confidence level as string
     */
    public String getConfidenceLevel() {
        if (confidenceScore == null) return "UNKNOWN";
        if (confidenceScore >= 0.70) return "HIGH";
        if (confidenceScore >= 0.55) return "MEDIUM";
        if (confidenceScore >= 0.40) return "LOW";
        return "VERY LOW";
    }
    
    /**
     * Check if response indicates urgency (for symptom responses)
     */
    public boolean isUrgent() {
        if (ragSymptomInfo != null) {
            return ragSymptomInfo.isUrgent();
        }
        return false;
    }
    
    /**
     * Get a summary of the response
     */
    public String getSummary() {
        if (isDrugInfoResponse()) {
            return String.format("Drug Info Response - Confidence: %s (%d%%)", 
                getConfidenceLevel(), getConfidencePercentage());
        } else if (isSymptomDiagnosisResponse()) {
            String urgency = ragSymptomInfo.getUrgencyLevel() != null ? 
                ragSymptomInfo.getUrgencyLevel() : "unknown";
            return String.format("Symptom Diagnosis Response - Urgency: %s, Confidence: %s (%d%%)", 
                urgency, getConfidenceLevel(), getConfidencePercentage());
        }
        return "RAG Response";
    }
}