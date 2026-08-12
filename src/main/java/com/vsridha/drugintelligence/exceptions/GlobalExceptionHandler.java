package com.vsridha.drugintelligence.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
	
    @ExceptionHandler(DrugNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleNoDrugFound(DrugNotFoundException ex){
    	return ResponseEntity.status(HttpStatus.NOT_FOUND)
    			.body(new ErrorResponse(
    	                "DRUG_NOT_FOUND",
    	                ex.getMessage()
    	            ));
		
	}

}
