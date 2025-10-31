package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayrollEntryResponseDTO {

	private Long payrollEntryId;
	 private Long empId;
	 private String empName;
//	 private String orgRole;
	 private Double grossSalary;
	 private Double bonus;
	 private Double deductions;
	 private Double netSalary;
	 private String status; 
	 private Double workingHours;
}
