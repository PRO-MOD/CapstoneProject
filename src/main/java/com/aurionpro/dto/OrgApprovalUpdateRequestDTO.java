package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrgApprovalUpdateRequestDTO {

	private Long organizationId;
    private String status;   // APPROVED / REJECTED
    private String remarks;
}
