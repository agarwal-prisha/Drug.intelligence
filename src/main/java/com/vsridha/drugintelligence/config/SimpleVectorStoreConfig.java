package com.vsridha.drugintelligence.config;
import java.io.File;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class SimpleVectorStoreConfig {
    
    @Value("${vector.store.file.path:./data/druginfo-vectorstore.json}")
    private String vectorStoreFilePath;
    
    @Value("${vector.store.symptominfo.path:./data/symptominfo-vectorstore.json}")
    private String symptomDrugStorePath;
    
    /**
     * Primary vector store for DrugInfo entities
     * Used for comprehensive drug information searches
     */
    @Primary
    @Bean(name = "drugInfoVectorStore")
    public VectorStore drugInfoVectorStore(EmbeddingModel embeddingModel) {
        log.info("🔧 Initializing SimpleVectorStore");
        log.info("📁 Vector store file: {}", vectorStoreFilePath);
        
        // Spring AI 1.1.0 uses builder pattern
        SimpleVectorStore vectorStore = SimpleVectorStore.builder(embeddingModel)
            .build();
        
        // Load existing vectors from file if it exists
        File vectorFile = new File(vectorStoreFilePath);
        if (vectorFile.exists()) {
            log.info("📥 Loading existing vectors from file...");
            try {
                vectorStore.load(vectorFile);
                log.info("✅ Loaded existing vector store");
            } catch (Exception e) {
                log.error("❌ Failed to load vector store, starting fresh", e);
            }
        } else {
            log.info("ℹ️  No existing vector store found, will create new one");
            
            // Ensure parent directory exists
            File parentDir = vectorFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                boolean created = parentDir.mkdirs();
                if (created) {
                    log.info("📁 Created directory: {}", parentDir.getAbsolutePath());
                }
            }
        }
		return vectorStore;
    }
        
            /**
             * Secondary vector store for SymptomDrug entities
             * Optimized for symptom-based drug searches
             */
            
        @Bean(name = "symptomDrugVectorStore")
        public VectorStore symptomDrugVectorStore(EmbeddingModel embeddingModel) {
            log.info("🔧 Initializing SymptomDrug VectorStore");
            log.info("📂 SymptomDrug store path: {}", symptomDrugStorePath);
            
            SimpleVectorStore vectorStore = SimpleVectorStore.builder(embeddingModel)
                    .build();
            File storeFile = new File(symptomDrugStorePath);
            
            if (storeFile.exists()) {
                log.info("📥 Loading existing SymptomDrug vector store from: {}", symptomDrugStorePath);
                try {
                    vectorStore.load(storeFile);
                    log.info("✅ SymptomDrug vector store loaded successfully");
                } catch (Exception e) {
                    log.error("❌ Failed to load SymptomDrug vector store, starting fresh", e);
                }
            } else {
                log.info("🆕 Creating new SymptomDrug vector store at: {}", symptomDrugStorePath);
                // Create parent directories if they don't exist
                storeFile.getParentFile().mkdirs();
            }
            
            return vectorStore;
        }
}