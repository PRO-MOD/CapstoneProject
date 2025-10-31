package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrgRoleResponseDTO {

	private Long orgRoleId;
    private String orgRoleName;
    private Double basicSalary;
    private Double hra;
    private Double da;
    private Double pf;
    private Double otherAllowances;
}
