package com.vsridha.drugintelligence.model;

import java.util.List;

import com.vsridha.drugintelligence.entity.DrugInfo;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
@Data
public class EnhancedDrugResponse {

	private DrugInfo drugInfo;
	private Double confidenceScore;
	private String enhancedExplanation;
	private List<SourceAttribution> sources;
}
