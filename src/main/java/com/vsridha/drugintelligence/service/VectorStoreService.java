package com.vsridha.drugintelligence.service;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.vsridha.drugintelligence.entity.DrugInfo;
import com.vsridha.drugintelligence.entity.SymptomInfo;
import com.vsridha.drugintelligence.model.AISearchResult;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

/**
 * Dual Vector Store Service supporting:
 * 1. DrugInfo - Comprehensive drug information
 * 2. SymptomInfo - Symptom-based diagnosis and treatment recommendations
 */
@Slf4j
@Service
public class VectorStoreService {
    
    private final VectorStore drugInfoVectorStore;
    private final VectorStore symptomInfoVectorStore;
    
    @Value("${vector.store.druginfo.path:./data/druginfo-vectorstore.json}")
    private String drugInfoStorePath;
    
    @Value("${vector.store.symptominfo.path:./data/symptominfo-vectorstore.json}")
    private String symptomInfoStorePath;
    
    public VectorStoreService(VectorStore drugInfoVectorStore, VectorStore symptomInfoVectorStore) {
        this.drugInfoVectorStore = drugInfoVectorStore;
        this.symptomInfoVectorStore = symptomInfoVectorStore;
    }
    
    @PostConstruct
    public void initialize() {
        log.info("✅ VectorStore service initialized with dual stores");
        log.info("📦 DrugInfo VectorStore: Comprehensive drug information");
        log.info("📦 SymptomInfo VectorStore: Symptom diagnosis & treatment");
        log.info("💾 DrugInfo storage: {}", drugInfoStorePath);
        log.info("💾 SymptomInfo storage: {}", symptomInfoStorePath);
    }
    
    // ==================== DRUGINFO OPERATIONS ====================
    
    public void saveDrugInfoVectorStore() {
        try {
            if (drugInfoVectorStore instanceof SimpleVectorStore simpleStore) {
                File file = new File(drugInfoStorePath);
                simpleStore.save(file);
                log.info("💾 DrugInfo vector store saved to: {}", drugInfoStorePath);
            }
        } catch (Exception e) {
            log.error("❌ Failed to save DrugInfo vector store", e);
        }
    }
    
    public void createDrugInfoEmbeddings(DrugInfo drugInfo) {
        try {
            log.info("🔨 Creating DrugInfo embeddings for: {}", drugInfo.getDrugName());
            
            List<Document> documents = new ArrayList<>();
            
            // Comprehensive embedding with all drug information
            if (drugInfo.getDescription() != null && !drugInfo.getDescription().trim().isEmpty()) {
                Map<String, Object> metadata = new HashMap<>();
                metadata.put("entityType", "DRUG_INFO");
                metadata.put("drugName", drugInfo.getDrugName());
                metadata.put("genericName", drugInfo.getGenericNameAsString());
                metadata.put("chunkType", "COMPREHENSIVE");
                metadata.put("createdAt", LocalDateTime.now().toString());
                
                String chunk = String.format(
                    "MEDICATION: %s (Generic: %s)\n\n" +
                    "DESCRIPTION: %s\n\n" +
                    "INDICATIONS: %s\n\n" +
                    "SIDE EFFECTS: %s\n\n" +
                    "CONTRAINDICATIONS: %s\n\n" +
                    "MANUFACTURER: %s",
                    drugInfo.getDrugName(),
                    drugInfo.getGenericNameAsString(),
                    drugInfo.getDescription() != null ? drugInfo.getDescription() : "",
                    drugInfo.getIndications() != null ? drugInfo.getIndications() : "",
                    drugInfo.getSideEffects() != null ? drugInfo.getSideEffects() : "",
                    drugInfo.getContraindications() != null ? drugInfo.getContraindications() : "",
                    drugInfo.getManufacturer() != null ? drugInfo.getManufacturer() : ""
                );
                
                documents.add(new Document(chunk, metadata));
                log.info("  ✅ Created COMPREHENSIVE DrugInfo chunk");
            }
            
            if (!documents.isEmpty()) {
                drugInfoVectorStore.add(documents);
                log.info("  ✅ SUCCESS: Added {} DrugInfo embeddings", documents.size());
            }
            
        } catch (Exception e) {
            log.error("  ❌ ERROR creating DrugInfo embeddings for: {}", drugInfo.getDrugName(), e);
            throw new RuntimeException("Failed to create DrugInfo embeddings", e);
        }
    }
    
    public List<AISearchResult> searchDrugInfo(String query, int topK) {
        try {
            log.info("🔍 Searching DrugInfo vector store for: {}", query);
            
            SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(0.0)
                .build();
            
            List<Document> results = drugInfoVectorStore.similaritySearch(searchRequest);
            log.info("DrugInfo search returned {} results", results.size());
            
            return convertToAISearchResults(results);
            
        } catch (Exception e) {
            log.error("Error in DrugInfo search for query: {}", query, e);
            return List.of();
        }
    }
    
    // ==================== SymptomInfo OPERATIONS ====================
    
    public void saveSymptomInfoVectorStore() {
        try {
            if (symptomInfoVectorStore instanceof SimpleVectorStore simpleStore) {
                File file = new File(symptomInfoStorePath);
                simpleStore.save(file);
                log.info("💾 SymptomInfo vector store saved to: {}", symptomInfoStorePath);
            }
        } catch (Exception e) {
            log.error("❌ Failed to save SymptomInfo vector store", e);
        }
    }
    
    /**
     * Create embeddings optimized for symptom-based diagnosis
     */
    public void createSymptomInfoEmbeddings(SymptomInfo SymptomInfo) {
        try {
            log.info("🔨 Creating SymptomInfo embeddings for symptom: {}", 
                SymptomInfo.getSymptom().substring(0, Math.min(50, SymptomInfo.getSymptom().length())));
            
            List<Document> documents = new ArrayList<>();
            Map<String, Object> metadata = new HashMap<>();
            
            metadata.put("entityType", "SYMPTOM_DRUG");
            metadata.put("symptomId", SymptomInfo.getId());
            metadata.put("symptom", SymptomInfo.getSymptom());
            metadata.put("urgencyLevel", SymptomInfo.getUrgencyLevel());
            metadata.put("possibleConditions", SymptomInfo.getPossibleConditionsAsString());
            metadata.put("chunkType", "SYMPTOM_DIAGNOSIS");
            metadata.put("createdAt", LocalDateTime.now().toString());
            
            // Rich embedding optimized for symptom matching
            String chunk = String.format(
                "PATIENT SYMPTOM: %s\n\n" +
                "POSSIBLE MEDICAL CONDITIONS:\n%s\n\n" +
                "URGENCY LEVEL: %s\n\n" +
                "OVER-THE-COUNTER TREATMENT OPTIONS:\n%s\n\n" +
                "PRESCRIPTION TREATMENT OPTIONS:\n%s\n\n" +
                "RECOMMENDED NEXT STEPS:\n%s\n\n" +
                "LIFESTYLE RECOMMENDATIONS:\n%s\n\n" +
                "When a patient experiences: %s, they may have: %s. " +
                "Available treatments include: %s",
                SymptomInfo.getSymptom(),
                SymptomInfo.getPossibleConditionsAsString(),
                SymptomInfo.getUrgencyLevel(),
                SymptomInfo.getOtcOptionsAsString(),
                SymptomInfo.getPrescriptionOptionsAsString(),
                SymptomInfo.getNextSteps() != null ? SymptomInfo.getNextSteps() : "Consult healthcare provider",
                SymptomInfo.getLifestyleRecommendationsAsString(),
                SymptomInfo.getSymptom(),
                SymptomInfo.getPossibleConditionsAsString(),
                SymptomInfo.getOtcOptionsAsString()
            );
            
            documents.add(new Document(chunk, metadata));
            
            symptomInfoVectorStore.add(documents);
            log.info("  ✅ SUCCESS: Added SymptomInfo embedding (Urgency: {})", 
                SymptomInfo.getUrgencyLevel());
            
        } catch (Exception e) {
            log.error("  ❌ ERROR creating SymptomInfo embeddings", e);
            throw new RuntimeException("Failed to create SymptomInfo embeddings", e);
        }
    }
    
    /**
     * Search SymptomInfo vector store for symptom-based diagnosis
     */
    @CircuitBreaker(name = "vectorStore", fallbackMethod = "fallbackSymptomSearch")
    public List<AISearchResult> searchSymptomInfos(String symptomQuery, int topK) {
        try {
            log.info("=== 🔍 SYMPTOM DIAGNOSIS SEARCH START ===");
            log.info("Query: '{}'", symptomQuery);
            log.info("TopK: {}", topK);
            
            // Enhanced query for better symptom matching
            String enhancedQuery = enhanceSymptomQuery(symptomQuery);
            log.debug("Enhanced query: {}", enhancedQuery);
            
            SearchRequest searchRequest = SearchRequest.builder()
                .query(enhancedQuery)
                .topK(topK)
                .similarityThreshold(0.0)
                .build();
            
            List<Document> results = symptomInfoVectorStore.similaritySearch(searchRequest);
            
            if (!results.isEmpty()) {
                log.info("✅ Found {} symptom diagnosis results", results.size());
                logSearchResults(results);
                return convertToAISearchResults(results);
            }
            
            log.warn("⚠️  No symptom matches found for query");
            return List.of();
            
        } catch (Exception e) {
            log.error("💥 Exception in symptom diagnosis search", e);
            return List.of();
        }
    }
    
    private List<AISearchResult> fallbackSymptomSearch(String query, int topK, Exception e) {
        log.warn("Circuit breaker triggered for SymptomInfo VectorStore", e);
        return Collections.emptyList();
    }
    
    // ==================== REINDEXING OPERATIONS ====================
    
    public void reindexAllDrugInfo(List<DrugInfo> allDrugs) {
        log.info("=== 🔄 REINDEXING {} DRUGINFO ENTITIES ===", allDrugs.size());
        
        int successCount = 0;
        int failCount = 0;
        
        for (DrugInfo drug : allDrugs) {
            try {
                createDrugInfoEmbeddings(drug);
                successCount++;
                
                if (successCount % 10 == 0) {
                    log.info("Progress: {}/{} DrugInfo entities reindexed", successCount, allDrugs.size());
                }
            } catch (Exception e) {
                log.error("Failed to reindex DrugInfo: {}", drug.getDrugName(), e);
                failCount++;
            }
        }
        
        saveDrugInfoVectorStore();
        
        log.info("=== ✅ DRUGINFO REINDEXING COMPLETE ===");
        log.info("✅ Success: {}", successCount);
        log.info("❌ Failed: {}", failCount);
    }
    
    public void reindexAllSymptomInfos(List<SymptomInfo> allSymptomInfos) {
        log.info("=== 🔄 REINDEXING {} SymptomInfo ENTITIES ===", allSymptomInfos.size());
        
        int successCount = 0;
        int failCount = 0;
        int urgentCount = 0;
        
        for (SymptomInfo SymptomInfo : allSymptomInfos) {
            try {
                if (SymptomInfo.isUrgent()) {
                    urgentCount++;
                }
                
                createSymptomInfoEmbeddings(SymptomInfo);
                successCount++;
                
                if (successCount % 10 == 0) {
                    log.info("Progress: {}/{} SymptomInfo entities reindexed", 
                        successCount, allSymptomInfos.size());
                }
            } catch (Exception e) {
                log.error("Failed to reindex SymptomInfo: {}", SymptomInfo.getId(), e);
                failCount++;
            }
        }
        
        saveSymptomInfoVectorStore();
        
        log.info("=== ✅ SymptomInfo REINDEXING COMPLETE ===");
        log.info("✅ Success: {}", successCount);
        log.info("❌ Failed: {}", failCount);
        log.info("🚨 Urgent symptoms: {}", urgentCount);
    }
    
    // ==================== HELPER METHODS ====================
    
    public String enhanceSymptomQuery(String userQuery) {
        return String.format(
            "Patient experiencing: %s. " +
            "Find matching symptoms, possible conditions, and treatment recommendations.",
            userQuery.trim().toLowerCase()
        );
    }
    
    private void logSearchResults(List<Document> results) {
        log.info("📊 Search Results:");
        for (int i = 0; i < results.size(); i++) {
            Document doc = results.get(i);
            Map<String, Object> meta = doc.getMetadata();
            log.info("  [{}] Type: {}, Urgency: {}, Distance: {}", 
                i + 1,
                meta.get("entityType"),
                meta.get("urgencyLevel"),
                meta.get("distance"));
        }
    }
    
    private List<AISearchResult> convertToAISearchResults(List<Document> documents) {
        log.debug("Converting {} documents to AISearchResults", documents.size());
        
        List<AISearchResult> results = new ArrayList<>();
        
        for (int i = 0; i < documents.size(); i++) {
            Document doc = documents.get(i);
            try {
                Map<String, Object> metadata = doc.getMetadata();
                
                AISearchResult result = AISearchResult.builder()
                    .content(doc.getText())
                    .drugName((String) metadata.get("drugName"))
                    .genericName((String) metadata.get("genericName"))
                    .symptom((String) metadata.get("symptom"))
                    .possibleConditions((String) metadata.get("possibleConditions"))
                    .urgencyLevel((String) metadata.get("urgencyLevel"))
                    .similarityScore((Double) metadata.get("distance"))
                    .chunkType((String) metadata.get("chunkType"))
                    .entityType((String) metadata.get("entityType"))
                    .build();
                
                results.add(result);
                
            } catch (Exception e) {
                log.error("Error converting document #{} to AISearchResult", i + 1, e);
            }
        }
        
        log.info("Successfully converted {} results", results.size());
        return results;
    }
}