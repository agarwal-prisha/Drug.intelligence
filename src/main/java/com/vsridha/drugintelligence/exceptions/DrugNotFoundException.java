package com.vsridha.drugintelligence.exceptions;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class DrugNotFoundException extends RuntimeException{
	
	private static final long serialVersionUID = 1L;
	private String message;

}
