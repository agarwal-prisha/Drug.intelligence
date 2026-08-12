package com.vsridha.drugintelligence.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vsridha.drugintelligence.model.MedicationInfo;
import com.vsridha.drugintelligence.model.SymptomDiagnosisResponse;
import com.vsridha.drugintelligence.service.DrugProcessingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@RestController
@RequestMapping("/api/drugs/")
@Tag(name = "Drug Intelligence", description = "APIs for Drug Intellignece System")
public class DrugIntelligenceController {

	private final DrugProcessingService drugService;

	public DrugIntelligenceController(DrugProcessingService drugService) {
		this.drugService = drugService;
	}


	/**
	 * API Version : 1
	 * 
	 * Drug Suggestion End point - Receives a query from the user
	 * @param query
	 * 
	 * Returns the MedicationInfo with symptoms via the indications
	 * @return
	 */
	@GetMapping("v1/suggestDrug")
	@Operation(
	        summary = "Get the drug suggestion for the symptom",
	        description = "Retrieves the medication info of all drugs and symptoms in the system"
	    )
	@ApiResponses(value = {
	        @ApiResponse(responseCode = "200", description = "Successfully retrieved drug suggestion for the symptom",
	            content = @Content(mediaType = "application/json",
	                schema = @Schema(implementation = MedicationInfo.class))),
	        @ApiResponse(responseCode = "500", description = "Internal server error")
	    })
	public ResponseEntity<SymptomDiagnosisResponse> getDrugSuggestion(@RequestParam(required=true) String query){
		log.info("Drug Intelligence Controller - Symptom received :{}",query);
		SymptomDiagnosisResponse diagnosis = drugService.getSymptomSuggestion(query);
		return ResponseEntity.ok(diagnosis);
	}


	/**
	 * API Version : 1
	 * 
	 * Drug Info End point - Receives a drugName from the user
	 * @param drugName
	 * 
	 * Returns the MedicationInfo with the drug info.
	 * @return
	 */
	@GetMapping("v1/explainDrug")
	@Operation(
	        summary = "Get the drug info for the drug name",
	        description = "Retrieves the medication info for the drug"
	    )
	@ApiResponses(value = {
	        @ApiResponse(responseCode = "200", description = "Successfully retrieved drug information for the drug name",
	            content = @Content(mediaType = "application/json",
	                schema = @Schema(implementation = MedicationInfo.class))),
	        @ApiResponse(responseCode = "500", description = "Internal server error")
	    })
	public ResponseEntity<MedicationInfo> getDrugInfoByDrugName(@RequestParam(required=true) String drugName){
		log.info("Drug Intelligence Controller - Drug Name received for the information:{}",drugName);
		MedicationInfo drugExp = drugService.getDrugInformation(drugName);
		return ResponseEntity.ok(drugExp);

	}


}
