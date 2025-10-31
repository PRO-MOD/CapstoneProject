package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeBankApprovalDTO {

	private Long empId;
	private String EmployeeName;
    private String status; // APPROVED / REJECTED
    private String bankAccountNumber;
    private String ifsc;
    private String remarks;

}
