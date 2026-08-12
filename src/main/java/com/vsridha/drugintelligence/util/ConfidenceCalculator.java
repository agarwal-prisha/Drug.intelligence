package com.vsridha.drugintelligence.util;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.vsridha.drugintelligence.model.AISearchResult;

@Component
public class ConfidenceCalculator {
    
    public double calculateEnsembleConfidence(List<AISearchResult> results, String query) {
        if (results.isEmpty()) return 0.0;
        
        double confidence = 0.0;
        
        // Factor 1: Best similarity score
        double bestSimilarity = results.stream()
            .mapToDouble(AISearchResult::getSimilarityScore)
            .max().orElse(0.0);
        
        confidence += bestSimilarity * 0.3;
        
        // Factor 2: Consensus (multiple results saying similar things)
        double consensus = calculateConsensus(results);
        confidence += consensus * 0.3;
        
        // Factor 3: Source diversity and quality
        double sourceQuality = calculateSourceQuality(results);
        confidence += sourceQuality * 0.2;
        
        // Factor 4: Query specificity
        double querySpecificity = calculateQuerySpecificity(query);
        confidence += querySpecificity * 0.2;
        
        return Math.max(0.0, Math.min(1.0, confidence));
    }
    
    private double calculateConsensus(List<AISearchResult> results) {
        // If multiple results have high similarity, increase confidence
        long highSimilarityCount = results.stream()
            .filter(r -> r.getSimilarityScore() > 0.8)
            .count();
        
        return Math.min(1.0, (double) highSimilarityCount / 3.0);
    }
    
    private double calculateSourceQuality(List<AISearchResult> results) {
        return results.stream()
            .map(r -> getSourceReliability(r.getSource()))
            .mapToDouble(Double::doubleValue)
            .average()
            .orElse(0.5);
    }
    
    private double calculateQuerySpecificity(String query) {
        // More specific queries get higher confidence
        String[] words = query.toLowerCase().split("\\s+");
        
        // Medical terms increase specificity
        long medicalTerms = Arrays.stream(words)
            .filter(word -> isMedicalTerm(word))
            .count();
        
        double specificity = 0.5 + (medicalTerms * 0.1);
        return Math.min(1.0, specificity);
    }
    
    private double getSourceReliability(String source) {
        if (source == null) return 0.5;
        
        // Rate different sources
        switch (source.toLowerCase()) {
            case "fda database": return 0.95;
            case "pubmed": return 0.90;
            case "kaggle drug dataset": return 0.75;
            case "clinical trials": return 0.85;
            default: return 0.5;
        }
    }
    
    private boolean isMedicalTerm(String word) {
        Set<String> medicalTerms = Set.of(
            "dosage", "side", "effects", "interaction", "contraindication",
            "adverse", "reaction", "symptoms", "treatment", "medication",
            "drug", "tablet", "capsule", "mg", "ml", "prescription"
        );
        return medicalTerms.contains(word);
    }
}
