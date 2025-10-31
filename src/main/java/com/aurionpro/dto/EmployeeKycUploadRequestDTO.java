package com.aurionpro.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeKycUploadRequestDTO {

//		private Long orgId;
	    private Long deptId;
	    private Long orgRoleId;
	    private String name;
	    @Email
	    private String email;
	    @Pattern(regexp = "^\\+91[6-9]\\d{9}$")
	    private String phone;
//	    @PastOrPresent
	    private String joiningDate;
	    private String password;
}
