package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BankApprovalRequestDTO {

	private Long payrollRunId;
    private String status;  // APPROVED / REJECTED
    private String remarks;
}
