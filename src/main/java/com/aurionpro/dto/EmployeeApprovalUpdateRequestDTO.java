package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeApprovalUpdateRequestDTO {

	 	private Long employeeId;
	    private String status; // APPROVED / REJECTED
	    private String remarks;
}
