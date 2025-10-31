package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrgRegisterResponseDTO {

	private Long orgId;
    private String name;
    private String email;
    private String status; 
    private String messsage; 
}
