package com.vsridha.drugintelligence.model;

import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
@Schema(description = "Medication Info model representing the drug and symptom information")
public class MedicationInfo {
    
    // Basic drug information
    @Schema(description = "Drug Name", example = "Acetaminophen", accessMode = Schema.AccessMode.READ_ONLY)
    private String drugName;
    
    @Schema(description = "List of generic name", example = "Acetaminophen", accessMode = Schema.AccessMode.READ_ONLY)
    private List<String> genericName;
    
    @Schema(description = "Brand names", example = "Tylenol", accessMode = Schema.AccessMode.READ_ONLY)
    private String brandNames;
    
    // RAG-generated content
    @Schema(description = "Description", example = "Acetaminophen is an analgesic", accessMode = Schema.AccessMode.READ_ONLY)
    private String description;
    @Schema(description = "Indications", example = "Relief of mind", accessMode = Schema.AccessMode.READ_ONLY)
    private String indications;
    @Schema(description = "Side Effects", example = "Headaches, cold", accessMode = Schema.AccessMode.READ_ONLY)
    private String sideEffects;
    @Schema(description = "Contraindications", example = "Severe liver damage", accessMode = Schema.AccessMode.READ_ONLY)
    private String contraIndications;
    @Schema(description = "Medical Disclaimer", example = "Seek the professional advice", accessMode = Schema.AccessMode.READ_ONLY)
    private String medicalDisclaimer;
    
    // Metadata
    @Schema(description = "Sources", accessMode = Schema.AccessMode.READ_ONLY)
    private Set<SourceAttribution> sources;
    @Schema(description = "Confidence Score", accessMode = Schema.AccessMode.READ_ONLY)
    private Double confidenceScore;
    @Schema(description = "Error Message", accessMode = Schema.AccessMode.READ_ONLY)
    private String errorMessage;
    
    // NEW: Symptom search specific fields
    @Schema(description = "Alternative Drugs", accessMode = Schema.AccessMode.READ_ONLY)
    private String alternativeDrugs;
    @Schema(description = "Searched Symptom", accessMode = Schema.AccessMode.READ_ONLY)
    private String searchedSymptom;
    @Schema(description = "Search Type", example = "Fuzzy", accessMode = Schema.AccessMode.READ_ONLY)
    private String searchType; // "DRUG_NAME", "SYMPTOM_BASED", "FUZZY"
    
    /**
     * Get confidence as percentage for display
     */
    public String getConfidencePercentage() {
        if (confidenceScore == null) return "N/A";
        return String.format("%.1f%%", confidenceScore * 100);
    }
    
    /**
     * Get confidence level label
     */
    public String getConfidenceLevel() {
        if (confidenceScore == null) return "UNKNOWN";
        if (confidenceScore >= 0.70) return "HIGH";
        if (confidenceScore >= 0.55) return "MEDIUM";
        if (confidenceScore >= 0.40) return "LOW";
        return "VERY LOW";
    }
    
    /**
     * Check if response is valid (no errors)
     */
    public boolean isValid() {
        return errorMessage == null || errorMessage.isEmpty();
    }
    
    /**
     * Check if this is a high-confidence match
     */
    public boolean isHighConfidence() {
        return confidenceScore != null && confidenceScore >= 0.70;
    }
}