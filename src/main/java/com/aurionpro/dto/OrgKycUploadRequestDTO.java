package com.aurionpro.dto;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrgKycUploadRequestDTO {

		private Long orgId;
		@Email
		private String email;
	    private String password;
	    private String token;
}
