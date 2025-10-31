package com.aurionpro.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.aurionpro.entity.InvoiceStatus;

import lombok.Data;

@Data
public class ClientInvoiceResponseDTO {

	private Long invoiceId;
    private String projectName;
    private String description;
    private Double amount;
    private LocalDate invoiceDate;
    private LocalDate dueDate;
    private InvoiceStatus status;
    private String documentUrl;
    private LocalDate paymentDate;
    private String rejectionReason;
    private Long clientId;
    private String clientName;
    private Long orgId;
    private String orgName;
    private LocalDateTime createdAt;
}
