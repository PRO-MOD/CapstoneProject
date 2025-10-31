package com.aurionpro.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrgRegisterRequestDTO {

	private String name;
	@Email
    private String email;
    private String password;
    @Pattern(regexp = "^\\+91[6-9]\\d{9}$")
    private String contactNumber;
}
