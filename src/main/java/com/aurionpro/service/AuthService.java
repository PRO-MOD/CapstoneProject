package com.aurionpro.service;

import com.aurionpro.dto.AuthRequestDTO;
import com.aurionpro.dto.AuthResponseDTO;
import com.aurionpro.dto.OrgRegisterRequestDTO;
import com.aurionpro.dto.OrgRegisterResponseDTO;

public interface AuthService {

	OrgRegisterResponseDTO registerOrganization(OrgRegisterRequestDTO registerRequestDTO);

	AuthResponseDTO login(AuthRequestDTO authRequestDTO);

	String verifyOrganizationEmail(String token);
}
