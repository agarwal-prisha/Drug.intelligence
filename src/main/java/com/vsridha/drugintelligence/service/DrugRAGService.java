package com.vsridha.drugintelligence.service;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.vsridha.drugintelligence.entity.DrugInfo;
import com.vsridha.drugintelligence.model.AISearchResult;
import com.vsridha.drugintelligence.model.RAGDrugInfo;
import com.vsridha.drugintelligence.model.RAGResponse;
import com.vsridha.drugintelligence.model.SourceAttribution;

import lombok.extern.slf4j.Slf4j;

/**
 * RAG Service for DrugInfo entities
 * Handles comprehensive drug information queries
 */
@Slf4j
@Service
public class DrugRAGService {
    
    private final VectorStoreService vectorStoreService;
    private final PromptService promptService;
    
    public DrugRAGService(VectorStoreService vectorStoreService, PromptService promptService) {
        this.vectorStoreService = vectorStoreService;
        this.promptService = promptService;
    }
    
    /**
     * Generate RAG response for drug information queries
     */
    public RAGResponse generateRAGResponse(String userQuery) {
        
        try {
            log.info("🔍 Generating RAG response for drug query: {}", userQuery);
            
            // Step 1: Retrieve relevant context from DrugInfo vector store
            List<AISearchResult> searchResults = vectorStoreService.searchDrugInfo(userQuery, 5);
            
            if (searchResults.isEmpty()) {
                log.warn("⚠️  No search results found for drug query: {}", userQuery);
                return buildNoResultsResponse(userQuery);
            }
            
            log.info("✅ Found {} search results", searchResults.size());
            
            // Step 2: Build context from retrieved documents
            String context = buildContext(searchResults);
            
            // Step 3: Generate enhanced prompt
            String ragPrompt = buildRAGPrompt(userQuery, context);
            
            // Step 4: Get AI completion
            String aiResponse = promptService.getDrugRAGCompletion(ragPrompt);
            
            log.info("✅ AI response generated successfully");
            
            // Step 5: Build response with attribution
            return RAGResponse.builder()
                .ragDrugInfo(extractResponseFields(aiResponse, new RAGDrugInfo()))
                .sources(extractSources(searchResults))
                .confidenceScore(calculateConfidence(searchResults))
                .queryUsed(userQuery)
                .contextUsed(context)
                .build();
            
        } catch (Exception e) {
            log.error("❌ Error generating RAG response for drug query: {}", userQuery, e);
            return buildErrorResponse(userQuery, e.getMessage());
        }
    }
    
    /**
     * Ensure drug is in vector store
     */
    public void ensureDrugInVectorStore(DrugInfo drug) {
        try {
            log.info("📥 Ensuring drug in vector store: {}", drug.getDrugName());
            vectorStoreService.createDrugInfoEmbeddings(drug);
        } catch (Exception e) {
            log.error("❌ Failed to add drug to vector store: {}", drug.getDrugName(), e);
        }
    }
    
    // ==================== PRIVATE HELPER METHODS ====================
    
    /**
     * Build context from search results
     */
    private String buildContext(List<AISearchResult> searchResults) {
        StringBuilder context = new StringBuilder();
        
        for (int i = 0; i < searchResults.size(); i++) {
            AISearchResult result = searchResults.get(i);
            context.append(String.format("Source %d:\n", i + 1));
            context.append("Drug: ").append(result.getDrugName()).append("\n");
            
            if (result.getGenericName() != null) {
                context.append("Generic Name: ").append(result.getGenericName()).append("\n");
            }
            
            context.append("Content: ").append(result.getContent()).append("\n");
            context.append("Chunk Type: ").append(result.getChunkType()).append("\n");
            
            if (result.getSource() != null) {
                context.append("Source: ").append(result.getSource()).append("\n");
            }
            
            context.append("\n");
        }
        
        return context.toString();
    }
    
    /**
     * Build RAG prompt for drug information
     */
    private String buildRAGPrompt(String userQuery, String context) {
        return String.format("""
            You are a medical information assistant providing comprehensive drug information.
            
            Answer the user's question based ONLY on the provided context from our drug database.
            
            CONTEXT FROM DRUG DATABASE:
            %s
            
            USER QUESTION: %s
            
            INSTRUCTIONS:
            1. Use ONLY the information provided in the context above
            2. If the context doesn't contain relevant information, say so clearly
            3. Provide detailed information covering:
               - **Description**: What the drug is and how it works
               - **Indications**: What conditions/symptoms it treats
               - **Side Effects**: Common and serious side effects to watch for
               - **Contraindications**: Who should not use this medication
               - **Interactions**: Important drug interactions (if available)
               - **When to Consult Doctor**: Warning signs and when to seek medical help
            4. Include source attribution (mention which drugs the information comes from)
            5. Format your response clearly with sections using ** for headlines
            6. End with this disclaimer: "**Medical Disclaimer**: This information is for educational purposes only and is not a substitute for professional medical advice, diagnosis, or treatment. Always consult your healthcare provider before starting, stopping, or changing any medication."
            7. Be clear and concise - avoid unnecessary medical jargon
            
            RESPONSE:
            """, context, userQuery);
    }
    
    /**
     * Extract sources from search results
     */
    private Set<SourceAttribution> extractSources(List<AISearchResult> searchResults) {
        return searchResults.stream()
            .map(result -> SourceAttribution.builder()
                .drugName(result.getDrugName())
                .source(result.getSource() != null ? result.getSource() : "Drug Database")
                .chunkType(result.getChunkType())
                .relevanceScore(result.getSimilarityScore() != null ? result.getSimilarityScore() : 0.85)
                .contentSnippet(truncateContent(result.getContent(), 150))
                .build())
            .collect(Collectors.toSet());
    }
    
    /**
     * Calculate confidence score from search results
     */
    private double calculateConfidence(List<AISearchResult> searchResults) {
        if (searchResults.isEmpty()) {
            return 0.0;
        }
        
        // Average the similarity scores
        double avgScore = searchResults.stream()
            .filter(r -> r.getSimilarityScore() != null)
            .mapToDouble(AISearchResult::getSimilarityScore)
            .average()
            .orElse(0.85);
        
        // Convert distance to similarity if needed (assuming cosine distance)
        // If scores are > 1, they're distances, not similarities
        if (avgScore > 1.0) {
            avgScore = 1.0 - (avgScore / 2.0);
        }
        
        return Math.max(0.0, Math.min(1.0, avgScore));
    }
    
    /**
     * Extract response fields from AI response
     */
    public RAGDrugInfo extractResponseFields(String ragResponse, RAGDrugInfo ragDrugInfo) {
        if (ragResponse == null || ragResponse.isEmpty()) {
            return ragDrugInfo;
        }

        // Extract Description
        String description = extractField(ragResponse, "Description");
        if (description != null) {
            ragDrugInfo.setDescription(description);
        }

        // Extract Indications (Uses)
        String indications = extractField(ragResponse, "(?:Indications?|Uses?)");
        if (indications != null) {
            ragDrugInfo.setIndications(indications);
        }

        // Extract Side Effects
        String sideEffects = extractField(ragResponse, "Side Effects?");
        if (sideEffects != null) {
            ragDrugInfo.setSideEffects(sideEffects);
        }

        // Extract Contraindications
        String contraindications = extractField(ragResponse, "Contraindications?");
        if (contraindications != null) {
            ragDrugInfo.setContraindications(contraindications);
        }

        // Extract Medical Disclaimer
        String disclaimer = extractField(ragResponse, "(?:Medical\\s*)?Disclaimer");
        if (disclaimer != null) {
            ragDrugInfo.setMedicalDisclaimer(disclaimer);
        }

        return ragDrugInfo;
    }
    
    /**
     * Extract a field from the response using regex
     */
    private String extractField(String text, String fieldName) {
        String pattern = "(?:^|\\n)\\s*(?:[-*#]+\\s*)?(?:\\*\\*)?\\s*" + fieldName + 
                        "\\s*(?:\\*\\*)?\\s*:?\\s*\\n?\\s*(.+?)(?=\\n\\s*(?:[-*#]+\\s*)?(?:\\*\\*)?\\s*" +
                        "(?:Description|Indications?|Uses?|Side Effects?|Contraindications?|Interactions?|" +
                        "When to (?:Consult|Call)|Medical Disclaimer|Disclaimer|Source|\\*\\*|###|$)|$)";
        
        Pattern p = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher m = p.matcher(text);
        
        return m.find() ? m.group(1).trim() : null;
    }
    
    /**
     * Truncate content to specified length
     */
    private String truncateContent(String content, int maxLength) {
        if (content == null) {
            return "";
        }
        if (content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength) + "...";
    }
    
    /**
     * Build no results response
     */
    private RAGResponse buildNoResultsResponse(String userQuery) {
        return RAGResponse.builder()
            .response("I don't have enough information to answer that question accurately. " +
                     "Please try rephrasing your question or ask about a specific medication.")
            .sources(Collections.emptySet())
            .confidenceScore(0.0)
            .queryUsed(userQuery)
            .build();
    }
    
    /**
     * Build error response
     */
    private RAGResponse buildErrorResponse(String userQuery, String errorMessage) {
        return RAGResponse.builder()
            .response("I'm sorry, I couldn't generate a response right now. Please try again later.")
            .confidenceScore(0.0)
            .sources(Collections.emptySet())
            .queryUsed(userQuery)
            .build();
    }
}