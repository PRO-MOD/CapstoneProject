package com.aurionpro.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VendorPaymentRequestDTO {

	   
	    @NotNull
	    private Double amount;

	    private String serviceDescription;

	    @FutureOrPresent
	    private LocalDate dueDate;

	    private String invoiceUrl;
}
