package com.aurionpro.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aurionpro.dto.CreateOrgRoleRequestDTO;
import com.aurionpro.dto.CreateOrgRoleResponseDTO;
import com.aurionpro.entity.OrgRole;
import com.aurionpro.entity.Organization;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.exception.UserApiException;
import com.aurionpro.mapper.OrgRoleMapper;
import com.aurionpro.repository.DepartmentRepository;
import com.aurionpro.repository.OrgRoleRepository;
import com.aurionpro.repository.OrganizationRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class OrgRoleServiceImpl implements OrgRoleService {

	private final OrgRoleRepository orgRoleRepository;
	private final OrganizationRepository organizationRepository;
	private final OrgRoleMapper orgRoleMapper;
	private final DepartmentRepository deptRepo;

	@Override
	public CreateOrgRoleResponseDTO createOrgRole(CreateOrgRoleRequestDTO dto,Organization org) {


		OrgRole orgRole = orgRoleMapper.toEntityOrgRole(dto);
		orgRole.setOrganization(org);

		OrgRole savedRole = orgRoleRepository.save(orgRole);

		return orgRoleMapper.toCreateOrgResponseDTO(savedRole);
	}

	@Override
	public List<CreateOrgRoleResponseDTO> getAllOrgRolesForOrg(Long orgId) {
	    List<OrgRole> all = orgRoleRepository.findByOrganizationOrgId(orgId); 
	    return all.stream()
	              .map(orgRoleMapper::toCreateOrgResponseDTO)
	              .collect(Collectors.toList());
	}
	
	@Override
	public void deleteOrgRole(Long id, String adminEmail) {
		Organization adminOrg = organizationRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResourceNotFound("Admin organization not found."));

        OrgRole orgRole = orgRoleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Role not found with ID: " + id));

        
        if (!orgRole.getOrganization().getOrgId().equals(adminOrg.getOrgId())) {
            throw new UserApiException(HttpStatus.FORBIDDEN, "You can only delete roles from your own organization.");
        }

        try {
            orgRoleRepository.delete(orgRole);
        } catch (DataIntegrityViolationException ex) {
            throw new UserApiException(HttpStatus.CONFLICT, 
                "Cannot delete role. It is currently assigned to one or more employees. Please reassign them first.");
        }
	}

}
