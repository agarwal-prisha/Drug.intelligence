package com.vsridha.drugintelligence.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DrugDTO {
	private String id;
	private String drugName;
	private List<String> genericName;
	private String brandNames;
	private String description;
	private String indications;
	private String sideEffects;
	private String medicalDisclaimer;
	private Double confidenceScore;

}
