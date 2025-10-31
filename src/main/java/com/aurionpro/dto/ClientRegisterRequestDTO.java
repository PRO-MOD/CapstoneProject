package com.aurionpro.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ClientRegisterRequestDTO {

	@NotBlank
    private String clientName;

    private String contactPerson;

    @Email
    private String email;

    @Pattern(regexp = "^\\+91[6-9]\\d{9}$")
    private String phoneNumber;

    private String address;

    @NotBlank
    private String password;
}
