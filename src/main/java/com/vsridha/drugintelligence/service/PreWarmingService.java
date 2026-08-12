package com.vsridha.drugintelligence.service;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vsridha.drugintelligence.entity.DrugInfo;
import com.vsridha.drugintelligence.repository.DrugInfoRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PreWarmingService  {

	@Autowired
    private DrugInfoRepository drugRepository;
    
    @Autowired
    private RedisCacheService cacheService;
    

    public void prewarmDrugs() {        
        try {
            // Fetch all drugs from MongoDB
            List<DrugInfo> allDrugs = drugRepository.findAll();
            log.info("Retrieved {} drugs from MongoDB", allDrugs.size());
            
            if (allDrugs.isEmpty()) {
                log.warn("No drugs found in MongoDB to prewarm");
                return;
            }
            
            // Cache all drugs
            CompletableFuture.runAsync(() -> {
                cacheService.cacheAllDrugsByName(allDrugs);
                log.info("Cached all drugs list by name");
            });
        }
        catch(Exception e) {
            log.error("Error during drug cache prewarming: {}", e.getMessage(), e);
        }
    
    }
}
