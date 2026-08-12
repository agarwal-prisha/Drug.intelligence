package com.vsridha.drugintelligence.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.vsridha.drugintelligence.entity.DrugInfo;

@Repository
public interface DrugInfoRepository extends MongoRepository<DrugInfo, String> {
	    List<DrugInfo> findByDrugNameIgnoreCase(String drugName);
	    List<DrugInfo> findByDrugName(String drugName);
}
