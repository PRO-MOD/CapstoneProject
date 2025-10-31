package com.aurionpro.dto;

import lombok.Data;

@Data
public class ClientRegisterResponseDTO {

	private Long clientId;
    private String clientName;
    private String email;
    private String phoneNumber;
    private String contactPerson;
    private String address;
    private boolean active=true;
    private String password;
}
