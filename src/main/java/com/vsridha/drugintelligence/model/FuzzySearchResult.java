package com.vsridha.drugintelligence.model;

import com.vsridha.drugintelligence.entity.DrugInfo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FuzzySearchResult {
	
	private DrugInfo drugInfo;
	private Double similarity;
	private Integer distance;
}
