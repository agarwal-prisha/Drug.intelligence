package com.vsridha.drugintelligence.entity;


import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SymptomDrug entity - Represents symptom-based diagnosis and treatment recommendations
 * This entity maps symptoms to possible conditions and treatment options
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "symptom_info")
@JsonIgnoreProperties(ignoreUnknown = true)
public class SymptomInfo {
    
    @Id
    private String id;
    
    /**
     * Primary symptom description
     * This is the main field for semantic search matching
     */
    @Field(name = "symptom")
    private String symptom;
    
    /**
     * List of possible medical conditions related to the symptom
     */
    @Field(name = "possibleConditions")
    private List<String> possibleConditions;
    
    /**
     * Urgency level: low, medium, high, emergency
     */
    @Field(name = "urgencyLevel")
    private String urgencyLevel;
    
    /**
     * Recommended next steps for the patient
     */
    @Field(name = "nextSteps")
    private String nextSteps;
    
    /**
     * Over-the-counter medication options
     */
    @Field(name = "otcOptions")
    private List<String> otcOptions;
    
    /**
     * Prescription medication options
     */
    @Field(name = "prescriptionOptions")
    private List<String> prescriptionOptions;
    
    /**
     * Lifestyle and self-care recommendations
     */
    @Field(name = "lifestyleRecommendations")
    private List<String> lifestyleRecommendations;
    
    @Field(name = "created_at")
    private String createdAt;
    
    @Field(name = "updated_at")
    private String updatedAt;
    
    // ==================== HELPER METHODS ====================
    
    /**
     * Check if entity is ready for embedding
     */
    public boolean isReadyForEmbedding() {
        return symptom != null && !symptom.trim().isEmpty() 
            && possibleConditions != null && !possibleConditions.isEmpty();
    }
    
    /**
     * Get a summary for logging
     */
    public String getSummary() {
        return String.format(
            "SymptomDrug[id=%s, symptom='%s', conditions=%d, urgency=%s, otcOptions=%d, prescriptionOptions=%d]",
            id,
            symptom != null ? (symptom.length() > 50 ? symptom.substring(0, 50) + "..." : symptom) : "N/A",
            possibleConditions != null ? possibleConditions.size() : 0,
            urgencyLevel != null ? urgencyLevel : "N/A",
            otcOptions != null ? otcOptions.size() : 0,
            prescriptionOptions != null ? prescriptionOptions.size() : 0
        );
    }
    
    /**
     * Check if symptom requires urgent medical attention
     */
    public boolean isUrgent() {
        return "high".equalsIgnoreCase(urgencyLevel) || "emergency".equalsIgnoreCase(urgencyLevel);
    }
    
    /**
     * Get all treatment options combined
     */
    public List<String> getAllTreatmentOptions() {
        List<String> allOptions = new java.util.ArrayList<>();
        if (otcOptions != null) {
            allOptions.addAll(otcOptions);
        }
        if (prescriptionOptions != null) {
            allOptions.addAll(prescriptionOptions);
        }
        return allOptions;
    }
    
    /**
     * Get possible conditions as comma-separated string
     */
    public String getPossibleConditionsAsString() {
        if (possibleConditions == null || possibleConditions.isEmpty()) {
            return "";
        }
        return String.join(", ", possibleConditions);
    }
    
    /**
     * Get OTC options as comma-separated string
     */
    public String getOtcOptionsAsString() {
        if (otcOptions == null || otcOptions.isEmpty()) {
            return "";
        }
        return String.join(", ", otcOptions);
    }
    
    /**
     * Get prescription options as comma-separated string
     */
    public String getPrescriptionOptionsAsString() {
        if (prescriptionOptions == null || prescriptionOptions.isEmpty()) {
            return "";
        }
        return String.join(", ", prescriptionOptions);
    }
    
    /**
     * Get lifestyle recommendations as formatted string
     */
    public String getLifestyleRecommendationsAsString() {
        if (lifestyleRecommendations == null || lifestyleRecommendations.isEmpty()) {
            return "";
        }
        return String.join("\n• ", lifestyleRecommendations);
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
     * Get urgency emoji for display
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
}