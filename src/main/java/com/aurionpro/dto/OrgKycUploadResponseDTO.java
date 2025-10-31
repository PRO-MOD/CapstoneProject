package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrgKycUploadResponseDTO {

	private Long orgId;
    private String orgName;
    private String email;
    private String status;
    private String kycDocumentUrl;
    
}
