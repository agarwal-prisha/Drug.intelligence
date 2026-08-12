package com.vsridha.drugintelligence.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vsridha.drugintelligence.entity.DrugInfo;
import com.vsridha.drugintelligence.exceptions.DrugNotFoundException;
import com.vsridha.drugintelligence.model.FuzzySearchResult;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FuzzySearchService {

	@Autowired
	private RedisCacheService redisCacheService;
	
	 public List<FuzzySearchResult> searchDrugs(String drugName, double similarityThreshold, int maxResults) {
		 try {
	        List<DrugInfo> allDrugs = redisCacheService.getAllDrugsFromCache();
	        
	        if (allDrugs.isEmpty()) {
	            throw new RuntimeException("No drugs found in cache. Please load data first.");
	        }
	        
	        return allDrugs.stream()
	            .map(drug -> {
	                String searchName = drugName.toLowerCase().trim();
	                String drugNameLower = drug.getDrugName().toLowerCase().trim();
	                
	                int distance = levenshteinDistance(searchName, drugNameLower);
	                double similarity = calculateSimilarity(searchName, drugNameLower, distance);
	                
	                return new FuzzySearchResult(drug, similarity, distance);
	            })
	            .filter(result -> result.getSimilarity() >= similarityThreshold)
	            .sorted((a, b) -> {
	                // Sort by similarity (descending), then by distance (ascending)
	                int similarityCompare = Double.compare(b.getSimilarity(), a.getSimilarity());
	                return similarityCompare != 0 ? similarityCompare : 
	                       Integer.compare(a.getDistance(), b.getDistance());
	            })
	            .limit(maxResults)
	            .collect(Collectors.toList());
		 }catch(Exception e) {
			 log.error("Error while computing fuzzy logic " + e.getMessage());
			 throw new DrugNotFoundException("Error while computing fuzzy logic " + e.getMessage());		 
			 }
	    }
	    
	    private int levenshteinDistance(String s1, String s2) {
	        int len1 = s1.length();
	        int len2 = s2.length();
	        
	        int[][] dp = new int[len1 + 1][len2 + 1];
	        
	        for (int i = 0; i <= len1; i++) {
	            dp[i][0] = i;
	        }
	        
	        for (int j = 0; j <= len2; j++) {
	            dp[0][j] = j;
	        }
	        
	        for (int i = 1; i <= len1; i++) {
	            for (int j = 1; j <= len2; j++) {
	                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
	                    dp[i][j] = dp[i - 1][j - 1];
	                } else {
	                    dp[i][j] = Math.min(
	                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
	                        dp[i - 1][j - 1] + 1
	                    );
	                }
	            }
	        }
	        
	        return dp[len1][len2];
	    }
	    
	    private double calculateSimilarity(String s1, String s2, int distance) {
	        int maxLength = Math.max(s1.length(), s2.length());
	        if (maxLength == 0) return 1.0;
	        return 1.0 - (double) distance / maxLength;
	    }
}
