package com.aurionpro.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayrollRunResponseDTO {

	private Long payrollRunId;
    private String batchName;
    private String batchMonth;
    private Integer batchSize;
    private String status;   
    private List<PayrollEntryResponseDTO> entries; 
    private String rejectionReason;
}
