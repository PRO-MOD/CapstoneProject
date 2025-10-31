package com.aurionpro.dto;

import java.util.List;

import com.aurionpro.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {

	 	private String token;
	    private List<String> roles;
	    private String orgId;
	    private String orgName;
}
