package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeApprovalResponseDTO {
	 private Long employeeId;
	 private String status;
	 private String remarks;
}
