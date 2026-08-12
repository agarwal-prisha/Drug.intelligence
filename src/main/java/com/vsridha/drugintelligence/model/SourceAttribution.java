package com.vsridha.drugintelligence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Source attribution for RAG responses
 * Supports both DrugInfo and SymptomDrug sources
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SourceAttribution {
    
    // ========== DRUGINFO FIELDS ==========
    
    /**
     * Drug name (for DrugInfo sources)
     */
    private String drugName;
    
    // ========== SYMPTOMDRUG FIELDS ==========
    
    /**
     * Symptom description (for SymptomDrug sources)
     */
    private String symptom;
    
    /**
     * Possible conditions (for SymptomDrug sources)
     */
    private String possibleConditions;
    
    /**
     * Urgency level (for SymptomDrug sources)
     */
    private String urgencyLevel;
    
    // ========== COMMON FIELDS ==========
    
    /**
     * Source reference (database name, URL, etc.)
     */
    private String source;
    
    /**
     * Type of content chunk
     */
    private String chunkType;
    
    /**
     * Relevance score (0.0 to 1.0)
     */
    private Double relevanceScore;
    
    /**
     * Short snippet of the content
     */
    private String contentSnippet;
    
    /**
     * Entity type (DRUG_INFO or SYMPTOM_DRUG)
     */
    private String entityType;
    
    // ========== HELPER METHODS ==========
    
    /**
     * Check if this is a DrugInfo source
     */
    public boolean isDrugInfoSource() {
        return drugName != null && !drugName.isEmpty();
    }
    
    /**
     * Check if this is a SymptomDrug source
     */
    public boolean isSymptomDrugSource() {
        return symptom != null && !symptom.isEmpty();
    }
    
    /**
     * Get display name for the source
     */
    public String getDisplayName() {
        if (isDrugInfoSource()) {
            return "Drug: " + drugName;
        } else if (isSymptomDrugSource()) {
            return "Symptom: " + (symptom.length() > 50 ? symptom.substring(0, 50) + "..." : symptom);
        }
        return "Unknown Source";
    }
    
    /**
     * Get relevance as percentage
     */
    public int getRelevancePercentage() {
        if (relevanceScore == null) return 0;
        return (int) Math.round(relevanceScore * 100);
    }
}