package com.aurionpro.service;

import java.util.List;

import com.aurionpro.dto.CreateOrgRoleRequestDTO;
import com.aurionpro.dto.CreateOrgRoleResponseDTO;
import com.aurionpro.entity.Organization;

public interface OrgRoleService {

	CreateOrgRoleResponseDTO createOrgRole(CreateOrgRoleRequestDTO dto,Organization org);
	List<CreateOrgRoleResponseDTO>getAllOrgRolesForOrg(Long orgId);
	void deleteOrgRole(Long id, String adminEmail);
}
