package com.aurionpro.mapper;

import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.AuthRequestDTO;
import com.aurionpro.dto.AuthResponseDTO;
import com.aurionpro.entity.User;

@Component
public class AuthMapper {

	  private final ModelMapper modelMapper;

	    public AuthMapper(ModelMapper modelMapper) {
	        this.modelMapper = modelMapper;
	    }

	    public User toEntityUser(AuthRequestDTO request) {
	        User user = new User();
	        user.setUsername(request.getEmail());
	        user.setPassword(request.getPassword());
	        return user;
	    }

	    public AuthResponseDTO toAuthResponseDTO(User user, String token) {
	        AuthResponseDTO authResponseDTO = new AuthResponseDTO();
	        authResponseDTO.setToken(token);
	        authResponseDTO.setOrgId(
	                user.getOrganization() != null ? user.getOrganization().getOrgName() : null
	        );
	        authResponseDTO.setRoles(
	                user.getRoles() != null
	                        ? user.getRoles().stream().map(r -> r.getRoleName()).collect(Collectors.toList())
	                        : null
	        );
	        return authResponseDTO;
	    }
}
