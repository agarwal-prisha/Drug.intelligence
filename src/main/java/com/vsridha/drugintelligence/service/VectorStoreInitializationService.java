package com.vsridha.drugintelligence.service;

import java.io.File;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import com.vsridha.drugintelligence.entity.DrugInfo;
import com.vsridha.drugintelligence.entity.SymptomInfo;
import com.vsridha.drugintelligence.model.AISearchResult;
import com.vsridha.drugintelligence.repository.DrugInfoRepository;
import com.vsridha.drugintelligence.repository.SymptomInfoRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Service to initialize vector stores on application startup.
 * Only loads embeddings if vector store files don't exist or are empty.
 * 
 * ✅ Runs ONCE on application start
 * ✅ Checks if embeddings already exist
 * ✅ Skips if vector store is already populated
 * ✅ Prevents redundant API calls to OpenAI
 */
@Slf4j
@Service
public class VectorStoreInitializationService {
    
    private final VectorStoreService vectorStoreService;
    private final SymptomInfoRepository symptomInfoRepository;
    private final DrugInfoRepository drugInfoRepository;
    
    @Value("${vector.store.druginfo.path:./data/druginfo-vectorstore.json}")
    private String drugInfoStorePath;
    
    @Value("${vector.store.symptominfo.path:./data/symptominfo-vectorstore.json}")
    private String symptomInfoStorePath;
    
    @Value("${vector.store.auto-initialize:true}")
    private boolean autoInitialize;
    
    @Value("${vector.store.force-reindex:false}")
    private boolean forceReindex;
    
    private volatile boolean initialized = false;
    
    public VectorStoreInitializationService(
            VectorStoreService vectorStoreService,
            SymptomInfoRepository symptomInfoRepository,
            DrugInfoRepository drugInfoRepository) {
        this.vectorStoreService = vectorStoreService;
        this.symptomInfoRepository = symptomInfoRepository;
        this.drugInfoRepository = drugInfoRepository;
    }
    
    /**
     * Initialize vector stores on application startup
     * Only runs if auto-initialize is enabled and stores are empty
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initializeVectorStores() {
        if (!autoInitialize) {
            log.info("⏸️  Vector store auto-initialization is disabled");
            return;
        }
        
        if (initialized) {
            log.info("✅ Vector stores already initialized");
            return;
        }
        
        log.info("🚀 ========================================");
        log.info("🚀 VECTOR STORE INITIALIZATION STARTING");
        log.info("🚀 ========================================");
        
        try {
            // Check if we need to initialize
            boolean symptomStoreExists = checkVectorStoreExists(symptomInfoStorePath);
            boolean drugStoreExists = checkVectorStoreExists(drugInfoStorePath);
            
            // Initialize SymptomInfo vector store
            if (forceReindex || !symptomStoreExists || !hasSymptomEmbeddings()) {
                log.info("📊 SymptomInfo vector store needs initialization");
                initializeSymptomInfoStore();
            } else {
                log.info("✅ SymptomInfo vector store already populated - SKIPPING");
            }
            
            // Initialize DrugInfo vector store
            if (forceReindex || !drugStoreExists || !hasDrugEmbeddings()) {
                log.info("📊 DrugInfo vector store needs initialization");
                initializeDrugInfoStore();
            } else {
                log.info("✅ DrugInfo vector store already populated - SKIPPING");
            }
            
            initialized = true;
            
            log.info("🎉 ========================================");
            log.info("🎉 VECTOR STORE INITIALIZATION COMPLETE");
            log.info("🎉 ========================================");
            
        } catch (Exception e) {
            log.error("❌ Failed to initialize vector stores", e);
            log.error("💡 Tip: Check your OpenAI API key and quota");
        }
    }
    
    /**
     * Initialize SymptomInfo vector store
     */
    private void initializeSymptomInfoStore() {
        try {
            List<SymptomInfo> symptoms = symptomInfoRepository.findAll();
            
            if (symptoms.isEmpty()) {
                log.warn("⚠️  No symptoms found in database - skipping SymptomInfo initialization");
                return;
            }
            
            log.info("📊 Found {} symptoms to index", symptoms.size());
            log.info("💰 Estimated cost: ${} (assuming text-embedding-3-small)", 
                calculateEstimatedCost(symptoms.size(), 500));
            
            int successCount = 0;
            int skipCount = 0;
            int urgentCount = 0;
            
            for (int i = 0; i < symptoms.size(); i++) {
                SymptomInfo symptom = symptoms.get(i);
                
                try {
                    if (symptom.isUrgent()) {
                        urgentCount++;
                    }
                    
                    vectorStoreService.createSymptomInfoEmbeddings(symptom);
                    successCount++;
                    
                    // Progress indicator
                    if ((i + 1) % 10 == 0 || (i + 1) == symptoms.size()) {
                        log.info("Progress: {}/{} symptoms indexed", i + 1, symptoms.size());
                    }
                    
                    // Rate limiting - avoid hitting OpenAI rate limits
                    if ((i + 1) % 50 == 0) {
                        log.info("⏸️  Pausing for rate limit (processed {} symptoms)...", i + 1);
                        Thread.sleep(1000); // 1 second pause every 50 embeddings
                    }
                    
                } catch (Exception e) {
                    skipCount++;
                    log.warn("⚠️  Failed to index symptom #{}: {}", i + 1, e.getMessage());
                }
            }
            
            // Save the vector store to disk
            vectorStoreService.saveSymptomInfoVectorStore();
            
            log.info("✅ SymptomInfo Store Initialized:");
            log.info("   ✅ Success: {} symptoms", successCount);
            log.info("   ⚠️  Skipped: {} symptoms", skipCount);
            log.info("   🚨 Urgent: {} symptoms", urgentCount);
            log.info("   💾 Saved to: {}", symptomInfoStorePath);
            
        } catch (Exception e) {
            log.error("❌ Failed to initialize SymptomInfo store", e);
            throw new RuntimeException("SymptomInfo initialization failed", e);
        }
    }
    
    /**
     * Initialize DrugInfo vector store
     */
    private void initializeDrugInfoStore() {
        try {
            List<DrugInfo> drugs = drugInfoRepository.findAll();
            
            if (drugs.isEmpty()) {
                log.warn("⚠️  No drugs found in database - skipping DrugInfo initialization");
                return;
            }
            
            log.info("📊 Found {} drugs to index", drugs.size());
            log.info("💰 Estimated cost: ${} (assuming text-embedding-3-small)", 
                calculateEstimatedCost(drugs.size(), 800));
            
            int successCount = 0;
            int skipCount = 0;
            
            for (int i = 0; i < drugs.size(); i++) {
                DrugInfo drug = drugs.get(i);
                
                try {
                    vectorStoreService.createDrugInfoEmbeddings(drug);
                    successCount++;
                    
                    // Progress indicator
                    if ((i + 1) % 10 == 0 || (i + 1) == drugs.size()) {
                        log.info("Progress: {}/{} drugs indexed", i + 1, drugs.size());
                    }
                    
                    // Rate limiting
                    if ((i + 1) % 50 == 0) {
                        log.info("⏸️  Pausing for rate limit (processed {} drugs)...", i + 1);
                        Thread.sleep(1000);
                    }
                    
                } catch (Exception e) {
                    skipCount++;
                    log.warn("⚠️  Failed to index drug #{}: {}", i + 1, e.getMessage());
                }
            }
            
            // Save the vector store to disk
            vectorStoreService.saveDrugInfoVectorStore();
            
            log.info("✅ DrugInfo Store Initialized:");
            log.info("   ✅ Success: {} drugs", successCount);
            log.info("   ⚠️  Skipped: {} drugs", skipCount);
            log.info("   💾 Saved to: {}", drugInfoStorePath);
            
        } catch (Exception e) {
            log.error("❌ Failed to initialize DrugInfo store", e);
            throw new RuntimeException("DrugInfo initialization failed", e);
        }
    }
    
    /**
     * Check if vector store file exists and has content
     */
    private boolean checkVectorStoreExists(String path) {
        File file = new File(path);
        boolean exists = file.exists() && file.length() > 100; // > 100 bytes indicates real data
        
        if (exists) {
            log.info("✅ Vector store file exists: {} (size: {} bytes)", path, file.length());
        } else {
            log.info("⚠️  Vector store file missing or empty: {}", path);
        }
        
        return exists;
    }
    
    /**
     * Check if SymptomInfo vector store has embeddings by doing a test search
     */
    private boolean hasSymptomEmbeddings() {
        try {
            List<AISearchResult> results = vectorStoreService.searchSymptomInfos("test headache", 1);
            boolean hasData = !results.isEmpty();
            
            if (hasData) {
                log.info("✅ SymptomInfo vector store has existing embeddings");
            } else {
                log.info("⚠️  SymptomInfo vector store is empty");
            }
            
            return hasData;
        } catch (Exception e) {
            log.debug("Could not verify SymptomInfo embeddings: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Check if DrugInfo vector store has embeddings by doing a test search
     */
    private boolean hasDrugEmbeddings() {
        try {
            List<AISearchResult> results = vectorStoreService.searchDrugInfo("test aspirin", 1);
            boolean hasData = !results.isEmpty();
            
            if (hasData) {
                log.info("✅ DrugInfo vector store has existing embeddings");
            } else {
                log.info("⚠️  DrugInfo vector store is empty");
            }
            
            return hasData;
        } catch (Exception e) {
            log.debug("Could not verify DrugInfo embeddings: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Calculate estimated OpenAI API cost
     * Based on text-embedding-3-small: $0.02 / 1M tokens
     */
    private String calculateEstimatedCost(int itemCount, int avgTokensPerItem) {
        double totalTokens = itemCount * avgTokensPerItem;
        double cost = (totalTokens / 1_000_000.0) * 0.02; // $0.02 per 1M tokens
        return String.format("%.4f", cost);
    }
    
    /**
     * Manual method to force reindex (can be called from admin endpoint)
     */
    public void forceReindex() {
        log.info("🔄 FORCE REINDEX REQUESTED");
        initialized = false;
        initializeVectorStores();
    }
    
    /**
     * Get initialization status
     */
    public boolean isInitialized() {
        return initialized;
    }
    
    /**
     * Get vector store status
     */
    public String getStatus() {
        StringBuilder status = new StringBuilder();
        status.append("Vector Store Status:\n");
        status.append("- Initialized: ").append(initialized).append("\n");
        status.append("- SymptomInfo Store: ").append(checkVectorStoreExists(symptomInfoStorePath) ? "EXISTS" : "MISSING").append("\n");
        status.append("- DrugInfo Store: ").append(checkVectorStoreExists(drugInfoStorePath) ? "EXISTS" : "MISSING").append("\n");
        status.append("- Auto-initialize: ").append(autoInitialize).append("\n");
        status.append("- Force reindex: ").append(forceReindex).append("\n");
        return status.toString();
    }
}