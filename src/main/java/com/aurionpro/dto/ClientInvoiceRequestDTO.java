package com.aurionpro.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import lombok.Data;

@Data
public class ClientInvoiceRequestDTO {

	 	private String projectName;          
	    private String description;          
	    private Double amount;
	    @FutureOrPresent
	    private LocalDate dueDate;
	    private String documentUrl;          
	    private Long clientId;     
}
