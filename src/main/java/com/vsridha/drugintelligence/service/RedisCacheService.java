package com.vsridha.drugintelligence.service;


import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.vsridha.drugintelligence.entity.DrugInfo;
import com.vsridha.drugintelligence.entity.SymptomInfo;
import com.vsridha.drugintelligence.repository.DrugInfoRepository;
import com.vsridha.drugintelligence.repository.SymptomInfoRepository;

import jakarta.annotation.PostConstruct;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service

public class RedisCacheService {

    private static final int CACHE_EXPIRATION_HOURS = 24;
    private static final String DRUG_NAME_KEY_PREFIX = "drug:name:";
    private static final String ALL_DRUGS_KEY_PREFIX = "drug:all";
    private static final String SYMPTOM_NAME_KEY_PREFIX = "symptom:name:";
    private static final String ALL_SYMPTOMS_KEY_PREFIX = "symptom:all";
	
    private final DrugInfoRepository drugInfoRepository;
	private final SymptomInfoRepository symptomInfoRepository;
	private final VectorStoreService vectorStoreService;
    private final RedisTemplate<String, Object> redisTemplate;


	public RedisCacheService(DrugInfoRepository drugInfoRepository,
			SymptomInfoRepository symptomInfoRepository,
			VectorStoreService vectorStoreService,
			RedisTemplate<String, Object> redisTemplate) {
	
		this.drugInfoRepository = drugInfoRepository;
		this.symptomInfoRepository = symptomInfoRepository;
		this.vectorStoreService = vectorStoreService;
		this.redisTemplate =redisTemplate;
	}
	
	@PostConstruct
	public void cacheAllDrugsAndSymptoms() {
		prewarmDrugs();
		prewarmSymptoms();
	}
	
	public void prewarmSymptoms(){
		try {
        List<SymptomInfo> allSymptoms = symptomInfoRepository.findAll();
        log.info("Retrieved {} symptoms from MongoDB", allSymptoms.size());
        
        if (allSymptoms.isEmpty()) {
            log.warn("No symptoms found in MongoDB to prewarm");
            return;
        }
     // Add symptoms to vector store asynchronously
        CompletableFuture.runAsync(() -> {
        	cacheAllSymptomsByName(allSymptoms);
            log.info("Cached all drugs and symptoms list by name");
        });
        
		} catch(Exception e) {
            log.error("Error during symptom cache prewarming: {}", e.getMessage(), e);
        }

	}
	
	public void prewarmDrugs() {        
        try {
            // Fetch all drugs from MongoDB
            List<DrugInfo> allDrugs = drugInfoRepository.findAll();
            log.info("Retrieved {} drugs from MongoDB", allDrugs.size());
            
            if (allDrugs.isEmpty()) {
                log.warn("No drugs found in MongoDB to prewarm");
                return;
            }
            
            // Cache all drugs
            CompletableFuture.runAsync(() -> {
                cacheAllDrugsByName(allDrugs);
                log.info("Cached all drugs and symptoms list by name");
            });
        }
        catch(Exception e) {
            log.error("Error during drug cache prewarming: {}", e.getMessage(), e);
        }
    
    }
	public void cacheDrugByName(String drugName, DrugInfo drug) {
	    String key = DRUG_NAME_KEY_PREFIX + drugName.toLowerCase();
	    redisTemplate.opsForValue().set(key, drug, CACHE_EXPIRATION_HOURS, TimeUnit.HOURS);
	}
	
	public void cacheSymptomByName(String symptom, SymptomInfo symptomInfo) {
	    String key = SYMPTOM_NAME_KEY_PREFIX + symptom.toLowerCase();
	    redisTemplate.opsForValue().set(key, symptomInfo, CACHE_EXPIRATION_HOURS, TimeUnit.HOURS);
	}
	
	public DrugInfo getDrugByNameFromCache(String drugName) {
	        String key = DRUG_NAME_KEY_PREFIX + drugName.toLowerCase();
	        return (DrugInfo) redisTemplate.opsForValue().get(key);
	}
	

	public SymptomInfo getSymptomInfoByNameFromCache(String symptom) {
        String key = SYMPTOM_NAME_KEY_PREFIX + symptom.toLowerCase();
        return (SymptomInfo) redisTemplate.opsForValue().get(key);
}
	public void cacheAllDrugsByName(List<DrugInfo> drugs) {
        for (DrugInfo drug : drugs) {
            if (drug.getDrugName() != null) {
                cacheDrugByName(drug.getDrugName(), drug);
            }
        }
	    redisTemplate.opsForValue().set(ALL_DRUGS_KEY_PREFIX, drugs, CACHE_EXPIRATION_HOURS, TimeUnit.HOURS);
    }
	
	public void cacheAllSymptomsByName(List<SymptomInfo> symptoms) {
        for (SymptomInfo symptom : symptoms) {
            if (symptom.getSymptom() != null) {
            	cacheSymptomByName(symptom.getSymptom(), symptom);
            }
        }
	    redisTemplate.opsForValue().set(ALL_SYMPTOMS_KEY_PREFIX, symptoms, CACHE_EXPIRATION_HOURS, TimeUnit.HOURS);
    }
	@SuppressWarnings("unchecked")
	public List<DrugInfo> getAllDrugsFromCache() {
	        return (List<DrugInfo>) redisTemplate.opsForValue().get(ALL_DRUGS_KEY_PREFIX);
	}
    
	@SuppressWarnings("unchecked")
	public List<SymptomInfo> getAllSymptomsFromCache() {
	        return (List<SymptomInfo>) redisTemplate.opsForValue().get(ALL_SYMPTOMS_KEY_PREFIX);
	}
    // Add cache eviction for updates
 	@CacheEvict(value = "drugInformation", key = "#drugName")
 	public void evictDrugCache(String drugName) {
 		log.info("Evicting cache for drug: {}", drugName);
 	}

 	// Clear all drug information cache
 	@CacheEvict(value = "drugInformation", allEntries = true)
 	public void clearAllDrugCache() {
 		log.info("Clearing all drug information cache");
 	}

 	// Clear all symptoms cache
 	@CacheEvict(value = "drug_query", key = "#symptomQuery", allEntries = true)
 	public void clearAllDrugQueryCache() {
 		log.info("Clearing all drug query information cache");
 	}
    
}
