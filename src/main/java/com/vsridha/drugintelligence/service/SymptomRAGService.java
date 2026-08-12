package com.vsridha.drugintelligence.service;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.vsridha.drugintelligence.entity.SymptomInfo;
import com.vsridha.drugintelligence.model.AISearchResult;
import com.vsridha.drugintelligence.model.RAGSymptomInfo;
import com.vsridha.drugintelligence.model.RAGResponse;
import com.vsridha.drugintelligence.model.SourceAttribution;
import com.vsridha.drugintelligence.repository.SymptomInfoRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * RAG Service for SymptomDrug entities
 * Handles symptom-based diagnosis and treatment recommendation queries
 */
@Slf4j
@Service
public class SymptomRAGService {
    
    private final VectorStoreService vectorStoreService;
    private final SymptomInfoRepository symptomInfoRepository;
    private final PromptService promptService;
    
    public SymptomRAGService(VectorStoreService vectorStoreService, PromptService promptService, SymptomInfoRepository symptomInfoRepository) {
        this.vectorStoreService = vectorStoreService;
        this.promptService = promptService;
        this.symptomInfoRepository = symptomInfoRepository;
    }
    
    /**
     * Generate RAG response for symptom-based queries
     */
    public RAGResponse generateSymptomRAGResponse(String userQuery) {
        
        try {
            log.info("🔍 Generating RAG response for symptom query: {}", userQuery);
            
            // Step 1: Retrieve relevant context from SymptomDrug vector store
            List<AISearchResult> searchResults = vectorStoreService.searchSymptomInfos(userQuery, 5);
            
            if (searchResults.isEmpty()) {
                log.warn("⚠️  No search results found for symptom query: {}", userQuery);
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
                .ragSymptomInfo(extractResponseFields(aiResponse, new RAGSymptomInfo()))
                .sources(extractSources(searchResults))
                .confidenceScore(calculateConfidence(searchResults))
                .queryUsed(userQuery)
                .contextUsed(context)
                .build();
            
        } catch (Exception e) {
            log.error("❌ Error generating RAG response for symptom query: {}", userQuery, e);
            return buildErrorResponse(userQuery, e.getMessage());
        }
    }
    
    /**
     * Ensure symptom is in vector store
     */
    public void ensureSymptomEmbeddingsExist(String symptomQuery) {
        try {
            // Get all symptoms from repository
            List<SymptomInfo> symptoms = symptomInfoRepository.findAll();
            
            if (symptoms.isEmpty()) {
                log.warn("⚠️ No symptoms found in repository");
                return;
            }
            
            // Check if we need to add any symptoms to vector store
            // This is a one-time operation per symptom
            for (SymptomInfo symptom : symptoms) {
                try {
                    // You might want to check if it already exists first
                    // For now, createSymptomInfoEmbeddings should be idempotent
                    vectorStoreService.createSymptomInfoEmbeddings(symptom);
                } catch (Exception e) {
                    log.debug("Symptom might already exist in vector store: {}", 
                        symptom.getSymptom());
                }
            }
            
        } catch (Exception e) {
            log.error("❌ Error ensuring symptom embeddings exist", e);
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
            
            if (result.getSymptom() != null) {
                context.append("Symptom: ").append(result.getSymptom()).append("\n");
            }
            
            if (result.getPossibleConditions() != null) {
                context.append("Possible Conditions: ").append(result.getPossibleConditions()).append("\n");
            }
            
            if (result.getUrgencyLevel() != null) {
                context.append("Urgency Level: ").append(result.getUrgencyLevel()).append("\n");
            }
            
            context.append("Content: ").append(result.getContent()).append("\n");
            context.append("Chunk Type: ").append(result.getChunkType()).append("\n\n");
        }
        
        return context.toString();
    }
    
    /**
     * Build RAG prompt for symptom diagnosis
     */
    private String buildRAGPrompt(String userQuery, String context) {
        return String.format("""
            You are a medical information assistant providing symptom-based diagnosis and treatment recommendations.
            
            Answer the user's question based ONLY on the provided context from our symptom-diagnosis database.
            
            CONTEXT FROM SYMPTOM DATABASE:
            %s
            
            USER SYMPTOM QUERY: %s
            
            INSTRUCTIONS:
            1. Use ONLY the information provided in the context above
            2. If the context doesn't contain relevant information, say so clearly
            3. Provide comprehensive information covering:
               - **Matched Symptom**: The symptom description that matches the query
               - **Possible Conditions**: List the possible medical conditions
               - **Urgency Level**: State the urgency level (low/medium/high/emergency) with appropriate emoji
               - **Next Steps**: Provide clear guidance on what the patient should do
               - **OTC Treatment Options**: List over-the-counter medication options (if available)
               - **Prescription Options**: List prescription medication options (if available)
               - **Lifestyle Recommendations**: Provide self-care and lifestyle advice
               - **When to Seek Immediate Care**: Warning signs that require urgent medical attention
            4. If urgency is HIGH or EMERGENCY, emphasize this clearly at the beginning
            5. Format your response clearly with sections using ** for headlines
            6. End with this disclaimer: "**Medical Disclaimer**: This information is for educational purposes only and is not a substitute for professional medical advice, diagnosis, or treatment. If you are experiencing a medical emergency, call emergency services immediately. Always consult your healthcare provider for accurate diagnosis and appropriate treatment."
            7. Be clear, empathetic, and provide actionable guidance
            
            RESPONSE:
            """, context, userQuery);
    }
    
    /**
     * Extract sources from search results
     */
    private Set<SourceAttribution> extractSources(List<AISearchResult> searchResults) {
        return searchResults.stream()
            .map(result -> SourceAttribution.builder()
                .symptom(result.getSymptom())
                .possibleConditions(result.getPossibleConditions())
                .urgencyLevel(result.getUrgencyLevel())
                .source("Symptom Diagnosis Database")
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
        if (avgScore > 1.0) {
            avgScore = 1.0 - (avgScore / 2.0);
        }
        
        return Math.max(0.0, Math.min(1.0, avgScore));
    }
    
    /**
     * Extract response fields from AI response
     */
    public RAGSymptomInfo extractResponseFields(String ragResponse, RAGSymptomInfo ragSymptomInfo) {
        if (ragResponse == null || ragResponse.isEmpty()) {
            return ragSymptomInfo;
        }

        // Extract Matched Symptom
        String matchedSymptom = extractField(ragResponse, "Matched Symptom");
        if (matchedSymptom != null) {
            ragSymptomInfo.setMatchedSymptom(matchedSymptom);
        }

        // Extract Possible Conditions
        String possibleConditions = extractField(ragResponse, "Possible Conditions?");
        if (possibleConditions != null) {
            ragSymptomInfo.setPossibleConditions(possibleConditions);
        }

        // Extract Urgency Level
        String urgencyLevel = extractField(ragResponse, "Urgency Level");
        if (urgencyLevel != null) {
            ragSymptomInfo.setUrgencyLevel(urgencyLevel);
        }

        // Extract Next Steps
        String nextSteps = extractField(ragResponse, "Next Steps?");
        if (nextSteps != null) {
            ragSymptomInfo.setNextSteps(nextSteps);
        }

        // Extract OTC Treatment Options
        String otcOptions = extractField(ragResponse, "OTC Treatment Options?");
        if (otcOptions != null) {
            ragSymptomInfo.setOtcTreatmentOptions(otcOptions);
        }

        // Extract Prescription Options
        String prescriptionOptions = extractField(ragResponse, "Prescription Options?");
        if (prescriptionOptions != null) {
            ragSymptomInfo.setPrescriptionOptions(prescriptionOptions);
        }

        // Extract Lifestyle Recommendations
        String lifestyleRecs = extractField(ragResponse, "Lifestyle Recommendations?");
        if (lifestyleRecs != null) {
            ragSymptomInfo.setLifestyleRecommendations(lifestyleRecs);
        }

        // Extract When to Seek Care
        String seekCare = extractField(ragResponse, "When to Seek (?:Immediate )?Care");
        if (seekCare != null) {
            ragSymptomInfo.setWhenToSeekCare(seekCare);
        }

        // Extract Medical Disclaimer
        String disclaimer = extractField(ragResponse, "(?:Medical\\s*)?Disclaimer");
        if (disclaimer != null) {
            ragSymptomInfo.setMedicalDisclaimer(disclaimer);
        }

        return ragSymptomInfo;
    }
    
    /**
     * Extract a field from the response using regex
     */
    private String extractField(String text, String fieldName) {
        String pattern = "(?:^|\\n)\\s*(?:[-*#]+\\s*)?(?:\\*\\*)?\\s*" + fieldName + 
                        "\\s*(?:\\*\\*)?\\s*:?\\s*\\n?\\s*(.+?)(?=\\n\\s*(?:[-*#]+\\s*)?(?:\\*\\*)?\\s*" +
                        "(?:Matched Symptom|Possible Conditions?|Urgency Level|Next Steps?|" +
                        "OTC Treatment Options?|Prescription Options?|Lifestyle Recommendations?|" +
                        "When to Seek|Medical Disclaimer|Disclaimer|Source|\\*\\*|###|$)|$)";
        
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
        RAGSymptomInfo noResults = new RAGSymptomInfo();
        noResults.setMedicalDisclaimer(
            "I don't have enough information to provide a diagnosis for your symptoms. " +
            "Please consult a healthcare professional for accurate diagnosis and treatment. " +
            "If you are experiencing severe symptoms or a medical emergency, call emergency services immediately."
        );
        
        return RAGResponse.builder()
            .ragSymptomInfo(noResults)
            .response("No matching symptoms found in database.")
            .sources(Collections.emptySet())
            .confidenceScore(0.0)
            .queryUsed(userQuery)
            .build();
    }
    
    /**
     * Build error response
     */
    private RAGResponse buildErrorResponse(String userQuery, String errorMessage) {
        RAGSymptomInfo errorInfo = new RAGSymptomInfo();
        errorInfo.setMedicalDisclaimer(
            "I'm sorry, I couldn't process your query right now. " +
            "Please consult a healthcare professional for medical advice."
        );
        
        return RAGResponse.builder()
            .ragSymptomInfo(errorInfo)
            .response("Unable to generate response at this time.")
            .confidenceScore(0.0)
            .sources(Collections.emptySet())
            .queryUsed(userQuery)
            .build();
    }
}