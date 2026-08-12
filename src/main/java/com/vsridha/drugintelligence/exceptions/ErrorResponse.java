package com.vsridha.drugintelligence.exceptions;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorResponse {
	String title;
	String errorMessage;

}
