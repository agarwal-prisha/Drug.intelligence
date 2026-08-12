package com.vsridha.drugintelligence.model;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
public class DrugExplanation {
	
//	@JsonProperty("drugName")
	private String drugName;
//	@JsonProperty("generic_name")
	private String genericName;
//	@JsonProperty("brand_names")
	private String brandName;
	private String dosageForm;
	private String plainEnglishExplanation;
	private String commonUses;
	private String howItWorks;
	private String whatItTreats;
	private String commonSideEffects;
	private List<String> sources;
	private String importantWarnings;
	private String confidenceLevel;
	private String medicalDisclaimer;
	private LocalDateTime createdAt;
	private LocalDateTime lastUpdated;
	public String getDrugName() {
		return drugName;
	}
	public void setDrugName(String drugName) {
		this.drugName = drugName;
	}
	public String getGenericName() {
		return genericName;
	}
	public void setGenericName(String genericName) {
		this.genericName = genericName;
	}
	public String getBrandName() {
		return brandName;
	}
	public void setBrandName(String brandName) {
		this.brandName = brandName;
	}
	public String getDosageForm() {
		return dosageForm;
	}
	public void setDosageForm(String dosageForm) {
		this.dosageForm = dosageForm;
	}
	public String getPlainEnglishExplanation() {
		return plainEnglishExplanation;
	}
	public void setPlainEnglishExplanation(String plainEnglishExplanation) {
		this.plainEnglishExplanation = plainEnglishExplanation;
	}
	public String getCommonUses() {
		return commonUses;
	}
	public void setCommonUses(String commonUses) {
		this.commonUses = commonUses;
	}
	public String getHowItWorks() {
		return howItWorks;
	}
	public void setHowItWorks(String howItWorks) {
		this.howItWorks = howItWorks;
	}
	public String getWhatItTreats() {
		return whatItTreats;
	}
	public void setWhatItTreats(String whatItTreats) {
		this.whatItTreats = whatItTreats;
	}
	public String getCommonSideEffects() {
		return commonSideEffects;
	}
	public void setCommonSideEffects(String commonSideEffects) {
		this.commonSideEffects = commonSideEffects;
	}
	public List<String> getSources() {
		return sources;
	}
	public void setSources(List<String> sources) {
		this.sources = sources;
	}
	public String getImportantWarnings() {
		return importantWarnings;
	}
	public void setImportantWarnings(String importantWarnings) {
		this.importantWarnings = importantWarnings;
	}
	public String getConfidenceLevel() {
		return confidenceLevel;
	}
	public void setConfidenceLevel(String confidenceLevel) {
		this.confidenceLevel = confidenceLevel;
	}
	public String getMedicalDisclaimer() {
		return medicalDisclaimer;
	}
	public void setMedicalDisclaimer(String medicalDisclaimer) {
		this.medicalDisclaimer = medicalDisclaimer;
	}
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
	public LocalDateTime getLastUpdated() {
		return lastUpdated;
	}
	public void setLastUpdated(LocalDateTime lastUpdated) {
		this.lastUpdated = lastUpdated;
	}
	
	
	
	

}
