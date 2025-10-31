package com.aurionpro.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.dto.CreateOrgRoleRequestDTO;
import com.aurionpro.dto.CreateOrgRoleResponseDTO;
import com.aurionpro.entity.Organization;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.service.OrgRoleService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/org-roles")
@RequiredArgsConstructor
public class OrgRoleController {

    private final OrgRoleService orgRoleService;
    private final OrganizationRepository orgRepo;

    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<CreateOrgRoleResponseDTO> createOrgRole(
    		@Valid
            @RequestBody CreateOrgRoleRequestDTO requestDTO,Principal principal) {

    	String email = principal.getName(); 
	    Organization org = orgRepo.findByEmail(email)
	                        .orElseThrow(() -> new ResourceNotFound("Organization not found"));
	                        
    	
        CreateOrgRoleResponseDTO response = orgRoleService.createOrgRole(requestDTO,org);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @GetMapping
    public ResponseEntity<List<CreateOrgRoleResponseDTO>>getAllOrgRoles(@Valid Principal principal){
    	String email = principal.getName(); 
	    Long orgId = orgRepo.findByEmail(email)
	                        .orElseThrow(() -> new ResourceNotFound("Organization not found"))
	                        .getOrgId();
    	 return ResponseEntity.ok(orgRoleService.getAllOrgRolesForOrg(orgId));
    }
    
    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteOrgRole(@PathVariable Long id, Principal principal) {
        String adminEmail = principal.getName();
        orgRoleService.deleteOrgRole(id, adminEmail);
        return ResponseEntity.ok("Role deleted successfully.");
    }
}
