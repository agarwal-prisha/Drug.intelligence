package com.vsridha.drugintelligence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RAGDrugInfo {
	private String description;
	private String medicalDisclaimer;
	private String contraindications;
	private String indications;
	private String sideEffects;
}
