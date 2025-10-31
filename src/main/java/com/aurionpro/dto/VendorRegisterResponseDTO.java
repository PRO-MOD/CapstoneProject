package com.aurionpro.dto;

import lombok.Data;

@Data
public class VendorRegisterResponseDTO {

	   private Long vendorId;
	    private String vendorName;
	    private String email;
	    private String phoneNumber;
	    private String address;
	    private boolean canLogin;
	    private String password;
	    private String bankAccountNumber;
}
