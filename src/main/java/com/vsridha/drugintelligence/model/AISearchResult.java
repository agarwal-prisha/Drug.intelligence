package com.vsridha.drugintelligence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic search result from AI vector store
 * Supports both DrugInfo and SymptomDrug entity types
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AISearchResult {
    
    // ========== COMMON FIELDS ==========
    
    /**
     * The content/text of the search result
     */
    private String content;
    
    /**
     * Similarity/distance score from vector search
     */
    private Double similarityScore;
    
    /**
     * Source of the information
     */
    private String source;
    
    /**
     * Type of chunk (e.g., COMPREHENSIVE, SYMPTOM_DIAGNOSIS)
     */
    private String chunkType;
    
    /**
     * Entity type (DRUG_INFO or SYMPTOM_DRUG)
     */
    private String entityType;
    
    // ========== DRUGINFO SPECIFIC FIELDS ==========
    
    /**
     * Drug name (for DrugInfo entities)
     */
    private String drugName;
    
    /**
     * Generic name (for DrugInfo entities)
     */
    private String genericName;
    
    // ========== SYMPTOMDRUG SPECIFIC FIELDS ==========
    
    /**
     * Symptom description (for SymptomDrug entities)
     */
    private String symptom;
    
    /**
     * Possible medical conditions
     */
    private String possibleConditions;
    
    /**
     * Urgency level (low, medium, high, emergency)
     */
    private String urgencyLevel;
    
    // ========== HELPER METHODS ==========
    
    /**
     * Check if this is from DrugInfo entity
     */
    public boolean isDrugInfo() {
        return "DRUG_INFO".equals(entityType);
    }
    
    /**
     * Check if this is from SymptomDrug entity
     */
    public boolean isSymptomDrug() {
        return "SYMPTOM_DRUG".equals(entityType);
    }
    
    /**
     * Check if symptom is urgent
     */
    public boolean isUrgent() {
        if (urgencyLevel == null) return false;
        String level = urgencyLevel.toLowerCase();
        return "high".equals(level) || "emergency".equals(level);
    }
    
    /**
     * Get urgency emoji
     */
    public String getUrgencyEmoji() {
        if (urgencyLevel == null) return "ℹ️";
        
        return switch (urgencyLevel.toLowerCase()) {
            case "emergency" -> "🚨";
            case "high" -> "⚠️";
            case "medium" -> "⚡";
            case "low" -> "ℹ️";
            default -> "ℹ️";
        };
    }
    
    /**
     * Get a short summary
     */
    public String getSummary() {
        if (isSymptomDrug()) {
            return String.format(
                "Symptom: %s, Conditions: %s, Urgency: %s %s, Score: %.3f",
                symptom != null ? (symptom.length() > 30 ? symptom.substring(0, 30) + "..." : symptom) : "N/A",
                possibleConditions != null ? possibleConditions : "N/A",
                urgencyLevel != null ? urgencyLevel : "N/A",
                getUrgencyEmoji(),
                similarityScore != null ? similarityScore : 0.0
            );
        } else {
            return String.format(
                "Drug: %s, Generic: %s, Type: %s, Score: %.3f",
                drugName != null ? drugName : "N/A",
                genericName != null ? genericName : "N/A",
                entityType,
                similarityScore != null ? similarityScore : 0.0
            );
        }
    }
}