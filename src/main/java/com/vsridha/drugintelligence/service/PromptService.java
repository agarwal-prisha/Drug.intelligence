package com.vsridha.drugintelligence.service;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PromptService {

	    private final ChatClient chatClient;

	    public PromptService(ChatClient.Builder chatBuilder) {
	        chatClient = chatBuilder.build();
	    }

	    public String drugAssistance(String drugName, String genericName, String brandNames, String indication) {
	        
	        PromptTemplate promptTemplate = new PromptTemplate(
	        		"You are a medical information assistant.\n\n" +
	        		        "Explain the drug '{drugName}' in simple terms.\n\n" +
	        		        "Drug Information Available:\n" +
	        		        "- Generic Name: {genericName}\n" +
	        		        "- Brand Names: {brandNames}\n" +
	        		        "- FDA Information: {indication}\n\n" +
	        		        "Please provide:\n" +
	        		        "1. What this medication is used for (in simple language)\n" +
	        		        "2. How it works in the body\n" +
	        		        "3. Common side effects to be aware of\n" +
	        		        "4. Important warnings or precautions\n" +
	        		        "5. When to contact a doctor (REQUIRED - provide specific symptoms or situations)\n\n" +
	        		        "IMPORTANT: You MUST respond with valid JSON only. No markdown, no code blocks, no additional text.\n\n" +
	        		        "Required JSON structure:\n" +
	        		        "{\n" +
	        		        "  \"whatItsDusedFor\": \"string (required)\",\n" +
	        		        "  \"howItWorks\": \"string (required)\",\n" +
	        		        "  \"commonSideEffects\": [\"string array (required)\"],\n" +
	        		        "  \"warningsAndPrecautions\": [\"string array (required)\"],\n" +
	        		        "  \"whenToCallDoctor\": [\"string array (REQUIRED - must have at least 3 items)\"],\n" +
	        		        "  \"medicalDisclaimer\": \"string (required)\",\n" +
	        		        "  \"confidenceLevel\": \"High|Medium|Low (required)\",\n" +
	        		        "  \"sources\": \"string (required)\"\n" +
	        		        "}\n\n" +
	        		        "For 'whenToCallDoctor', include specific situations like:\n" +
	        		        "- Severe or persistent side effects\n" +
	        		        "- Signs of allergic reactions\n" +
	        		        "- Unusual symptoms\n" +
	        		        "- Drug interactions concerns\n" +
	        		        "- Any emergency symptoms\n\n" +
	        		        "Respond with ONLY the JSON object, nothing else."
	        		    	        );

	        Prompt prompt = promptTemplate.create(Map.of(
	            "drugName", drugName,
	            "genericName", genericName,
	            "brandNames", brandNames,
	            "indication", indication
	        ));

	        return chatClient.prompt(prompt)
	            .call()
	            .chatResponse()
	            .getResult()
	            .getOutput()
	            .getText();
	    }

	    public String getDrugRAGCompletion(String promptString) {
	        // No need for PromptTemplate if there are no variables to substitute
	        return chatClient.prompt(promptString)
	            .call()
	            .chatResponse()
	            .getResult()
	            .getOutput()
	            .getText();
	    }
	    
	    
	    public String extractDrugAndSymptomName(String rawQuery) {
	        String rawQueryPrompt= """
	            Extract ONLY the medication/drug name/any symptom from this query.
	            Fix any typos. Return just the drug name/symptom.
	            
	            Query: "%s"
	            
	            Raw Query:""".formatted(rawQuery);
	        
	        return chatClient.prompt(rawQueryPrompt)
	        		.call()
		            .chatResponse()
		            .getResult()
		            .getOutput()
		            .getText()
		            .trim()
		            .toLowerCase();
	    }
	}
	
