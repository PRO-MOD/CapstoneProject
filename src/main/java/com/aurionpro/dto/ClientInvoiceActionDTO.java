package com.aurionpro.dto;

import java.time.LocalDate;

import com.aurionpro.entity.InvoiceStatus;

import lombok.Data;

@Data
public class ClientInvoiceActionDTO {

	 	private InvoiceStatus status;           // APPROVED / PAID / REJECTED
	    private LocalDate paymentDate;          // if PAID
	    private String rejectionReason;         // if REJECTED
	    private String documentUrl;             // optional updated doc
}
