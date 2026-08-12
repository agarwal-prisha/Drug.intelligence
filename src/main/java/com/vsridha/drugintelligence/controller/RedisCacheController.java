package com.vsridha.drugintelligence.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vsridha.drugintelligence.service.RedisCacheService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/redis/cache")
public class RedisCacheController {
	
	public final RedisCacheService redisCacheService;
	

	public RedisCacheController(RedisCacheService redisCacheService) {
		this.redisCacheService = redisCacheService;
	}

	@DeleteMapping("/evict/allDrugs")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<String> deleteCache(){
		redisCacheService.clearAllDrugCache();
		return ResponseEntity.ok("Deleted cache");
	}
	
	@DeleteMapping("/evict/drug_query")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<String> deleteQueryCache(){
		redisCacheService.clearAllDrugQueryCache();
		return ResponseEntity.ok("Deleted query cache");
	}
}
