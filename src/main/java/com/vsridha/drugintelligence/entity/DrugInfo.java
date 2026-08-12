package com.vsridha.drugintelligence.entity;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "drug_info")
@JsonIgnoreProperties(ignoreUnknown=true)
public class DrugInfo {
	
    @Id
    private String id;
    
    @NotBlank(message = "Drug name is required")
    @Field(name = "name")
    private String drugName;
    
    // FIXED: Changed to List<String> to match MongoDB data
    @Field(name = "generic_name")
    private List<String> genericName;
    
    @Field(name = "brand_name")
    private String brandNames;
    
    @Field(name = "description")
    private String description;
    
    @Field(name = "strength")
    private String strength;
 
    @Field(name = "manufacturer")
    private String manufacturer;
    
    // FIXED: Changed to String (not List<String>) - your current data is String
    @Field(name = "side_effects")
    private String sideEffects;
      
    @Field(name = "interactions")
    private String interactions;
    
    // CRITICAL: This field is used for symptom matching
    @Field(name = "indications")
    private String indications;
    
    @Field(name = "contraindications")
    private String contraindications;
    
    @Field(name = "dosage_form")
    private String dosageForm;
    
    @Field(name = "fda_approval_date")
    private String fdaApprovalDate;

    @Field(name = "created_at")
    private String createdAt;
    
    @Field(name = "updated_at")
    private String updatedAt;
    
    // HELPER: Get generic name as String (first element or empty)
    public String getGenericNameAsString() {
        if (genericName != null && !genericName.isEmpty()) {
            return genericName.get(0);
        }
        return "";
    }
    
    // HELPER: Check if drug has complete data for embeddings
    public boolean isReadyForEmbedding() {
        return drugName != null && !drugName.isEmpty() 
            && indications != null && !indications.isEmpty();
    }
    
    // HELPER: Get a short summary for logging
    public String getSummary() {
        return String.format("Drug: %s, Generic: %s, Has Indications: %s, Has Side Effects: %s",
            drugName,
            getGenericNameAsString(),
            indications != null && !indications.isEmpty(),
            sideEffects != null && !sideEffects.isEmpty());
    }
}