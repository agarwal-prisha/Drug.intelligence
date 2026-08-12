package com.vsridha.drugintelligence.model;

import java.util.Map;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SimilarityResult {
    private String id;
    private Double score;
    private Map<String, String> metadata;
}
