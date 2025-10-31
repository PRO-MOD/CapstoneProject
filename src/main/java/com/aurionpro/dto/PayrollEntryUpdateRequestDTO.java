package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayrollEntryUpdateRequestDTO {

	private Long empId;
    private Double workingHours;
    private Double deductions;
    private Double bonus;
}
