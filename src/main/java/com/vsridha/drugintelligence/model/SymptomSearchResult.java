package com.vsridha.drugintelligence.model;

import com.vsridha.drugintelligence.entity.DrugInfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class SymptomSearchResult {
	
	private DrugInfo drugInfo;
    
    /**
     * The specific indication/medical condition that matched
     */
    private String matchedIndication;
    
    /**
     * Similarity score (0.0 to 1.0) - higher is better match
     * Similar to fuzzy search confidence score
     */
    private Double similarityScore;
    
    /**
     * Snippet of content that matched the symptom query
     */
    private String contentSnippet;
    
    /**
     * Type of chunk that matched (GENERAL_INFO, SIDE_EFFECTS, etc.)
     */
    private String chunkType;
    
    /**
     * Get confidence percentage (for display)
     */
    public Double getConfidencePercentage() {
        return similarityScore != null ? similarityScore * 100 : 0.0;
    }
    
    /**
     * Check if this is a high-confidence match
     */
    public boolean isHighConfidence() {
        return similarityScore != null && similarityScore >= 0.75;
    }
    

}
