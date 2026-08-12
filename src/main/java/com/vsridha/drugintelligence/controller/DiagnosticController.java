package com.vsridha.drugintelligence.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vsridha.drugintelligence.entity.DrugInfo;
import com.vsridha.drugintelligence.entity.SymptomInfo;
import com.vsridha.drugintelligence.model.AISearchResult;
import com.vsridha.drugintelligence.repository.DrugInfoRepository;
import com.vsridha.drugintelligence.repository.SymptomInfoRepository;
import com.vsridha.drugintelligence.service.VectorStoreService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/diagnostic")
@RequiredArgsConstructor
public class DiagnosticController {
    
    private final VectorStoreService vectorStoreService;
    private final DrugInfoRepository drugInfoRepository;
    private final SymptomInfoRepository symptomInfoRepository;

    

   
    
    /**
     * Re-embed a specific drug (for testing)
     */
    @PostMapping("/reembed-drug")
    public ResponseEntity<Map<String, String>> reembedDrug(@RequestParam String drugName) {
        try {
            log.info("Re-embedding drug: {}", drugName);
            
            List<DrugInfo> drugs = drugInfoRepository.findByDrugNameIgnoreCase(drugName);
            
            if (drugs.isEmpty()) {
                return ResponseEntity.status(404)
                    .body(Map.of("error", "Drug not found: " + drugName));
            }
            
            DrugInfo drug = drugs.get(0);
            vectorStoreService.createDrugInfoEmbeddings(drug);
            
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Re-embedded drug: " + drugName,
                "indications", drug.getIndications() != null ? drug.getIndications() : "null",
                "sideEffects", drug.getSideEffects() != null ? drug.getSideEffects(): "null"
            ));
            
        } catch (Exception e) {
            log.error("Error re-embedding drug", e);
            return ResponseEntity.status(500)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Reindex all drugs (WARNING: This may take a while!)
     */
    @PostMapping("/reindex-all")
    public ResponseEntity<Map<String, Object>> reindexAll() {
        try {
            log.warn("⚠️  Starting full reindex - this may take several minutes!");
            
            List<DrugInfo> allDrugs = drugInfoRepository.findAll();
            List<SymptomInfo> allSymptoms = symptomInfoRepository.findAll();

            
            if (allDrugs.isEmpty()) {
                return ResponseEntity.status(404)
                    .body(Map.of("error", "No drugs found in database"));
            }
            
            vectorStoreService.reindexAllDrugInfo(allDrugs);
            vectorStoreService.reindexAllSymptomInfos(allSymptoms);

            
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "drugsReindexed", allDrugs.size(),
                "message", "Reindexing complete. Check logs for details."
            ));
            
        } catch (Exception e) {
            log.error("Error reindexing all drugs", e);
            return ResponseEntity.status(500)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Show sample drug data
     */
    @GetMapping("/sample-drug")
    public ResponseEntity<Map<String, Object>> getSampleDrug(@RequestParam(defaultValue = "Aspirin") String name) {
        try {
            List<DrugInfo> drugs = drugInfoRepository.findByDrugNameIgnoreCase(name);
            
            if (drugs.isEmpty()) {
                return ResponseEntity.status(404)
                    .body(Map.of("error", "Drug not found"));
            }
            
            DrugInfo drug = drugs.get(0);
            
            Map<String, Object> response = new HashMap<>();
            response.put("drugName", drug.getDrugName());
            response.put("genericName", drug.getGenericName());
            response.put("hasIndications", drug.getIndications() != null && !drug.getIndications().isEmpty());
            response.put("indicationsLength", drug.getIndications() != null ? drug.getIndications().length() : 0);
            response.put("indicationsPreview", drug.getIndications() != null ? 
                drug.getIndications().substring(0, Math.min(200, drug.getIndications().length())) : "null");
            response.put("hasSideEffects", drug.getSideEffects() != null && !drug.getSideEffects().isEmpty());
            response.put("sideEffectsCount", drug.getSideEffects() != null ? drug.getSideEffects().length() : 0);
            response.put("hasDescription", drug.getDescription() != null && !drug.getDescription().isEmpty());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error getting sample drug", e);
            return ResponseEntity.status(500)
                .body(Map.of("error", e.getMessage()));
        }
    }
}
