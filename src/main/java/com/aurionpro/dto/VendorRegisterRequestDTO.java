package com.aurionpro.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class VendorRegisterRequestDTO {

	    @NotBlank
	    private String vendorName;

	    @Email
	    private String email;

	    @Pattern(regexp = "^\\+91[6-9]\\d{9}$")
	    private String phoneNumber;

	    private String address;

	    @Pattern(regexp = "^[0-9]{10}$")
	    private String bankAccountNumber;

	    @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$")
	    private String ifsc;
	    
	    private String password;
}
