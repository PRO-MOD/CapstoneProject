package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrgApprovalResponseDTO {
	 private Long orgId;
	 private String status;
	 private String remarks;
	 private String rejectionReason;
}
