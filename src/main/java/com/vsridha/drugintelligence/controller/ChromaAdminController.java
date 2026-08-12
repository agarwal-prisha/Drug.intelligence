package com.vsridha.drugintelligence.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;

@RestController
@RequestMapping("/api/admin/chroma")
@CrossOrigin(origins = "*")
public class ChromaAdminController {

    @Value("${chroma.url:http://localhost:8000}")
    private String chromaUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/view")
    public ResponseEntity<Map<String, Object>> viewChromaData() {
        try {
            Map<String, Object> response = new HashMap<>();
            
            // Get all collections
            String collectionsUrl = chromaUrl + "/api/v2/collections";
            List<Map<String, Object>> collections = restTemplate.getForObject(collectionsUrl, List.class);
            
            List<Map<String, Object>> collectionsData = new ArrayList<>();
            
            if (collections != null) {
                for (Map<String, Object> collection : collections) {
                    Map<String, Object> collectionInfo = new HashMap<>();
                    String collectionName = (String) collection.get("name");
                    String collectionId = (String) collection.get("id");
                    
                    collectionInfo.put("name", collectionName);
                    collectionInfo.put("id", collectionId);
                    
                    // Get collection details and count
                    try {
                        String countUrl = chromaUrl + "/api/v2';[';;;;;;[/collections/" + collectionId + "/count";
                        Integer count = restTemplate.getForObject(countUrl, Integer.class);
                        collectionInfo.put("count", count);
                        
                        // Get sample documents (first 10)
                        String getUrl = chromaUrl + "/api/v1/collections/" + collectionId + "/get";
                        Map<String, Object> getRequest = new HashMap<>();
                        getRequest.put("limit", 10);
                        
                        Map<String, Object> documents = restTemplate.postForObject(getUrl, getRequest, Map.class);
                        collectionInfo.put("sampleDocuments", documents);
                        
                    } catch (Exception e) {
                        collectionInfo.put("error", "Could not fetch details: " + e.getMessage());
                    }
                    
                    collectionsData.add(collectionInfo);
                }
            }
            
            response.put("chromaUrl", chromaUrl);
            response.put("collections", collectionsData);
            response.put("totalCollections", collectionsData.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to connect to ChromaDB: " + e.getMessage());
            error.put("chromaUrl", chromaUrl);
            error.put("suggestion", "Make sure ChromaDB is running at " + chromaUrl);
            return ResponseEntity.status(500).body(error);
        }
    }

    @GetMapping("/collection/{collectionName}")
    public ResponseEntity<Map<String, Object>> viewCollection(
            @PathVariable String collectionName,
            @RequestParam(defaultValue = "100") int limit) {
        
        try {
            // Get collection by name
            String collectionsUrl = chromaUrl + "/api/v2/collections";
            List<Map<String, Object>> collections = restTemplate.getForObject(collectionsUrl, List.class);
            
            String collectionId = null;
            if (collections != null) {
                for (Map<String, Object> col : collections) {
                    if (collectionName.equals(col.get("name"))) {
                        collectionId = (String) col.get("id");
                        break;
                    }
                }
            }
            
            if (collectionId == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", "Collection not found: " + collectionName);
                return ResponseEntity.status(404).body(error);
            }
            
            // Get all documents from collection
            String getUrl = chromaUrl + "/api/v2/collections/" + collectionId + "/get";
            Map<String, Object> getRequest = new HashMap<>();
            getRequest.put("limit", limit);
            
            Map<String, Object> documents = restTemplate.postForObject(getUrl, getRequest, Map.class);
            
            Map<String, Object> response = new HashMap<>();
            response.put("collectionName", collectionName);
            response.put("collectionId", collectionId);
            response.put("documents", documents);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to fetch collection: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> checkHealth() {
        try {
            String healthUrl = chromaUrl + "/api/v2/heartbeat";
            Long heartbeat = restTemplate.getForObject(healthUrl, Long.class);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "connected");
            response.put("chromaUrl", chromaUrl);
            response.put("heartbeat", heartbeat);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "disconnected");
            error.put("chromaUrl", chromaUrl);
            error.put("error", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }
}
