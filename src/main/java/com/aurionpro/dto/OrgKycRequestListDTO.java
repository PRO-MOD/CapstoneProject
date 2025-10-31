package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrgKycRequestListDTO {
	   	private Long id;
	    private String orgName;
	    private String email;
	    private String status;       
	    private String kycDocumentUrl; 
	    
}
