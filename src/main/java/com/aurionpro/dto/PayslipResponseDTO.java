package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayslipResponseDTO {

	private Long payrollRunId;
    private Long employeeId;
    private String employeeName;
    private String departmentName;
    private String organizationName;
    private Integer month;
    private Double basicSalary;
    private Double hra;
    private Double da;
    private Double otherAllowances;
    private Double pf;
    private Double grossSalary;
    private Double bonus;
    private Double deductions;
    private Double netSalary;
    private String pdfUrl; // downloadable payslip
}
