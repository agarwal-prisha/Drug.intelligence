package com.vsridha.drugintelligence.dto;

import org.springframework.stereotype.Component;

import com.vsridha.drugintelligence.entity.DrugInfo;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Component
@NoArgsConstructor
public class EntityTransformer {

	public DrugInfo convertToEntity(DrugDTO dto) {
		DrugInfo drug = new DrugInfo();
		drug.setDrugName(dto.getDrugName());
		drug.setGenericName(dto.getGenericName());
		drug.setBrandNames(dto.getBrandNames());
		drug.setDescription(dto.getDescription());
		drug.setSideEffects(dto.getSideEffects());
		return drug;
	}
	
	public DrugDTO convertToDTO(DrugInfo drug) {
		DrugDTO dto = new DrugDTO();
		dto.setId(drug.getId());
		dto.setDrugName(drug.getDrugName());
		dto.setGenericName(drug.getGenericName());
		dto.setBrandNames(drug.getBrandNames());
		dto.setDescription(drug.getDescription());
		dto.setSideEffects(drug.getSideEffects());
		return dto;
	}

}
