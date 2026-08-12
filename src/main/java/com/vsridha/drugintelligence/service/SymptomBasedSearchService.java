package com.vsridha.drugintelligence.service;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.vsridha.drugintelligence.entity.SymptomInfo;
import com.vsridha.drugintelligence.model.AISearchResult;
import com.vsridha.drugintelligence.model.SymptomDiagnosisResponse;
import com.vsridha.drugintelligence.repository.SymptomInfoRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Service for symptom-based diagnosis using symptomInfo entity
 * Provides diagnosis, treatment recommendations, and urgency assessment
 */
@Slf4j
@Service
public class SymptomBasedSearchService {
    
    private final VectorStoreService vectorStoreService;
    private final SymptomInfoRepository symptomInfoRepository;
    private final SymptomRAGService symptomRAGService;
    private final RedisTemplate<String, Object> redisTemplate;

    // Similarity thresholds for symptom matching
    private static final double MIN_SIMILARITY_THRESHOLD = 0.40;
    private static final double HIGH_CONFIDENCE_THRESHOLD = 0.70;
    private static final double MEDIUM_CONFIDENCE_THRESHOLD = 0.55;
    
    private static final int MAX_SYMPTOM_RESULTS = 10;
    private static final int MAX_ALTERNATIVES = 3;
    
    public SymptomBasedSearchService(
            VectorStoreService vectorStoreService,
            SymptomInfoRepository symptomInfoRepository,
            SymptomRAGService symptomRAGService,
            RedisTemplate<String, Object> redisTemplate) {
        this.vectorStoreService = vectorStoreService;
        this.symptomInfoRepository = symptomInfoRepository;
        this.symptomRAGService = symptomRAGService;
        this.redisTemplate = redisTemplate;
    }
    
    /**
     * Get diagnosis and treatment recommendations based on symptom
     */
    public SymptomDiagnosisResponse getDiagnosisForSymptom(String symptomQuery) {
        log.info("💊 Getting diagnosis for symptom: {}", symptomQuery);
        
        // Check cache first
        String cacheKey = "symptom:diagnosis:" + symptomQuery.toLowerCase().trim();
        SymptomDiagnosisResponse cached = (SymptomDiagnosisResponse) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.info("📦 Cache hit for symptom diagnosis: {}", symptomQuery);
            return cached;
        }
        // Perform symptom-based search
        List<AISearchResult> searchResults = searchSymptoms(symptomQuery, MAX_SYMPTOM_RESULTS);
        
        // Check if we have any relevant results
        if (searchResults.isEmpty()) {
            log.warn("⚠️  No relevant diagnosis found for symptom: {}", symptomQuery);
            return buildNoResultsResponse(symptomQuery);
        }
        
        // Get best match
        AISearchResult bestMatch = searchResults.get(0);
        double bestScore = calculateProperSimilarity(bestMatch.getSimilarityScore());
        
        log.info("🎯 Best match - Symptom: {}, Score: {:.3f}, Urgency: {}", 
            bestMatch.getSymptom() != null ? 
                bestMatch.getSymptom().substring(0, Math.min(50, bestMatch.getSymptom().length())) : "N/A",
            bestScore,
            bestMatch.getUrgencyLevel());
        
        // Get the full symptomInfo entity from repository
        SymptomInfo symptomInfo = findsymptomInfoBySymptom(bestMatch.getSymptom());
        
        if (symptomInfo == null) {
            log.error("❌ Could not find symptomInfo entity for matched symptom");
            return buildErrorResponse(symptomQuery, "Unable to retrieve full diagnosis information");
        }
        
        // Build comprehensive diagnosis response
        SymptomDiagnosisResponse response = buildDiagnosisResponse(
            symptomQuery,
            symptomInfo,
            bestScore,
            searchResults.subList(1, Math.min(MAX_ALTERNATIVES + 1, searchResults.size()))
        );
        
        // Cache if confidence is medium or higher
        if (response != null && 
            response.getErrorMessage() == null &&
            bestScore >= MEDIUM_CONFIDENCE_THRESHOLD) {
            redisTemplate.opsForValue().set(
                cacheKey, 
                response, 
                Duration.ofHours(12)
            );
            log.info("💾 Cached diagnosis with confidence: {:.3f}", bestScore);
        }
        
        return response;
    }
    
    /**
     * Search for symptoms using vector store
     */
    private List<AISearchResult> searchSymptoms(String symptomQuery, int topK) {
        log.info("🔍 Searching symptoms for: {}", symptomQuery);
        
        try {
            // Search symptomInfo vector store
            List<AISearchResult> searchResults = vectorStoreService.searchSymptomInfos(
                symptomQuery, 
                topK
            );
            
            log.info("📊 Raw search returned {} results", searchResults.size());
            
            // Filter and sort by similarity
            List<AISearchResult> filteredResults = searchResults.stream()
                .filter(Objects::nonNull)
                .filter(result -> {
                    double similarity = calculateProperSimilarity(result.getSimilarityScore());
                    boolean isRelevant = similarity >= MIN_SIMILARITY_THRESHOLD;
                    log.debug("Symptom: {}, Score: {:.3f}, Relevant: {}", 
                        result.getSymptom() != null ? 
                            result.getSymptom().substring(0, Math.min(30, result.getSymptom().length())) : "N/A",
                        similarity,
                        isRelevant);
                    return isRelevant;
                })
                .sorted((a, b) -> Double.compare(
                    calculateProperSimilarity(b.getSimilarityScore()),
                    calculateProperSimilarity(a.getSimilarityScore())
                ))
                .collect(Collectors.toList());
            
            log.info("✅ Filtered to {} relevant results", filteredResults.size());
            
            return filteredResults;
                
        } catch (Exception e) {
            log.error("❌ Error searching symptoms: {}", symptomQuery, e);
            return List.of();
        }
    }
    
    /**
     * Find symptomInfo entity by symptom text
     */
    private SymptomInfo findsymptomInfoBySymptom(String symptom) {
        if (symptom == null) return null;
        
        try {
            // Try exact match first
            List<SymptomInfo> results = symptomInfoRepository.findBySymptom(symptom);
            if (!results.isEmpty()) {
                return results.get(0);
            }
            
            // Try contains search
            results = symptomInfoRepository.findBySymptomContaining(symptom);
            if (!results.isEmpty()) {
                return results.get(0);
            }
            
            log.warn("Could not find symptomInfo for symptom: {}", symptom);
            return null;
            
        } catch (Exception e) {
            log.error("Error finding symptomInfo by symptom", e);
            return null;
        }
    }
    
    /**
     * Build comprehensive diagnosis response
     */
    private SymptomDiagnosisResponse buildDiagnosisResponse(
            String symptomQuery,
            SymptomInfo symptomInfo,
            double confidenceScore,
            List<AISearchResult> alternatives) {
        
        // Build alternative matches
        List<SymptomDiagnosisResponse.AlternativeMatch> alternativeMatches = alternatives.stream()
            .map(result -> {
                double altScore = calculateProperSimilarity(result.getSimilarityScore());
                List<String> conditions = result.getPossibleConditions() != null ?
                    List.of(result.getPossibleConditions().split(",\\s*")) : List.of();
                
                return SymptomDiagnosisResponse.AlternativeMatch.builder()
                    .symptom(result.getSymptom())
                    .possibleConditions(conditions)
                    .confidenceScore(altScore)
                    .build();
            })
            .collect(Collectors.toList());
        
        String confidenceLevel = getConfidenceLevel(confidenceScore);
        String disclaimer = buildMedicalDisclaimer(symptomQuery, confidenceScore, symptomInfo.getUrgencyLevel());
        
        return SymptomDiagnosisResponse.builder()
            .symptomQuery(symptomQuery)
            .matchedSymptom(symptomInfo.getSymptom())
            .possibleConditions(symptomInfo.getPossibleConditions())
            .urgencyLevel(symptomInfo.getUrgencyLevel())
            .urgencyEmoji(symptomInfo.getUrgencyEmoji())
            .nextSteps(symptomInfo.getNextSteps())
            .otcOptions(symptomInfo.getOtcOptions())
            .prescriptionOptions(symptomInfo.getPrescriptionOptions())
            .lifestyleRecommendations(symptomInfo.getLifestyleRecommendations())
            .confidenceScore(confidenceScore)
            .confidenceLevel(confidenceLevel)
            .alternativeMatches(alternativeMatches)
            .medicalDisclaimer(disclaimer)
            .searchType("SYMPTOM_DIAGNOSIS")
            .sources(List.of("Symptom-Drug Database", "Medical Knowledge Base"))
            .build();
    }
    
    /**
     * Build no results response
     */
    private SymptomDiagnosisResponse buildNoResultsResponse(String symptomQuery) {
        return SymptomDiagnosisResponse.builder()
            .symptomQuery(symptomQuery)
            .errorMessage(String.format(
                "No diagnosis found for symptom: '%s'. " +
                "Please try:\n" +
                "• Using more specific descriptions\n" +
                "• Including location or duration of symptoms\n" +
                "• Describing associated symptoms\n" +
                "• Consulting a healthcare professional for accurate diagnosis",
                symptomQuery))
            .confidenceScore(0.0)
            .confidenceLevel("NONE")
            .searchType("SYMPTOM_DIAGNOSIS")
            .medicalDisclaimer("Always consult a qualified healthcare provider for medical advice.")
            .build();
    }
    
    /**
     * Build error response
     */
    private SymptomDiagnosisResponse buildErrorResponse(String symptomQuery, String error) {
        return SymptomDiagnosisResponse.builder()
            .symptomQuery(symptomQuery)
            .errorMessage(error)
            .confidenceScore(0.0)
            .searchType("SYMPTOM_DIAGNOSIS")
            .medicalDisclaimer("Please consult a healthcare professional.")
            .build();
    }
    
    /**
     * Build medical disclaimer with urgency awareness
     */
    private String buildMedicalDisclaimer(String symptomQuery, double confidenceScore, String urgencyLevel) {
        StringBuilder disclaimer = new StringBuilder();
        
        // Add confidence indicator
        if (confidenceScore >= HIGH_CONFIDENCE_THRESHOLD) {
            disclaimer.append(String.format(
                "✅ HIGH CONFIDENCE (%.0f%%): This diagnosis is highly relevant for '%s'. ",
                confidenceScore * 100, symptomQuery
            ));
        } else if (confidenceScore >= MEDIUM_CONFIDENCE_THRESHOLD) {
            disclaimer.append(String.format(
                "⚠️ MEDIUM CONFIDENCE (%.0f%%): This diagnosis may match '%s'. ",
                confidenceScore * 100, symptomQuery
            ));
        } else {
            disclaimer.append(String.format(
                "⚠️ LOW CONFIDENCE (%.0f%%): This diagnosis might match '%s'. ",
                confidenceScore * 100, symptomQuery
            ));
        }
        
        // Add urgency warning if applicable
        if ("high".equalsIgnoreCase(urgencyLevel) || "emergency".equalsIgnoreCase(urgencyLevel)) {
            disclaimer.append("\n\n🚨 URGENT: This condition may require immediate medical attention. ");
        }
        
        // Add standard disclaimer
        disclaimer.append(
            "\n\nThis information is for educational purposes only and is not a substitute for " +
            "professional medical advice, diagnosis, or treatment. Always seek the advice of your " +
            "physician or other qualified health provider with any questions you may have regarding " +
            "a medical condition."
        );
        
        return disclaimer.toString();
    }
    
    /**
     * Calculate proper similarity from cosine distance
     */
    private double calculateProperSimilarity(Double distance) {
        if (distance == null) {
            return 0.0;
        }
        
        // Cosine distance to similarity: similarity = 1 - (distance / 2)
        double similarity = 1.0 - (distance / 2.0);
        
        // Clamp to [0, 1] range
        return Math.max(0.0, Math.min(1.0, similarity));
    }
    
    /**
     * Get human-readable confidence level
     */
    private String getConfidenceLevel(double score) {
        if (score >= HIGH_CONFIDENCE_THRESHOLD) {
            return "HIGH";
        } else if (score >= MEDIUM_CONFIDENCE_THRESHOLD) {
            return "MEDIUM";
        } else if (score >= MIN_SIMILARITY_THRESHOLD) {
            return "LOW";
        } else {
            return "VERY LOW";
        }
    }
}