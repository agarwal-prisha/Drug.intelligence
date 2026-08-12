package com.vsridha.drugintelligence.dto;


import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class AIResponseDTO {
	
	private String plainEnglishExplanation;
    private String whatItTreats;
    private String howItWorks;
    private String commonSideEffects;
    private String whenToCallDoctor;
    private String importantWarnings;
    private String confidenceLevel;
	public String getPlainEnglishExplanation() {
		return plainEnglishExplanation;
	}
	public void setPlainEnglishExplanation(String plainEnglishExplanation) {
		this.plainEnglishExplanation = plainEnglishExplanation;
	}
	public String getWhatItTreats() {
		return whatItTreats;
	}
	public void setWhatItTreats(String whatItTreats) {
		this.whatItTreats = whatItTreats;
	}
	public String getHowItWorks() {
		return howItWorks;
	}
	public void setHowItWorks(String howItWorks) {
		this.howItWorks = howItWorks;
	}
	public String getCommonSideEffects() {
		return commonSideEffects;
	}
	public void setCommonSideEffects(String commonSideEffects) {
		this.commonSideEffects = commonSideEffects;
	}
	public String getWhenToCallDoctor() {
		return whenToCallDoctor;
	}
	public void setWhenToCallDoctor(String whenToCallDoctor) {
		this.whenToCallDoctor = whenToCallDoctor;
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
    
    

}
