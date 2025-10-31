package com.aurionpro.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.aurionpro.entity.PaymentStatus;

import lombok.Data;

@Data
public class VendorPaymentResponseDTO {

	private Long vendorPaymentId;
	private Long vendorId;
	private Long orgId;
	private Double amount;
	private LocalDate dueDate;
	private LocalDate paymentDate;
	private String serviceDescription;
	private PaymentStatus status;
	private String invoiceUrl;
	private LocalDateTime createdAt;
	private String rejectionReason;
}
