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

import com.aurionpro.dto.CreateDepartmentRequestDTO;
import com.aurionpro.dto.CreateDepartmentResponseDTO;
import com.aurionpro.entity.Organization;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.service.DepartmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;
    private final OrganizationRepository orgRepo;

    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<CreateDepartmentResponseDTO> createDepartment(
    		@Valid
            @RequestBody CreateDepartmentRequestDTO requestDTO,Principal principal) {
    	String email = principal.getName(); 
	    Organization org = orgRepo.findByEmail(email)
	                        .orElseThrow(() -> new ResourceNotFound("Organization not found"));
	                       
        CreateDepartmentResponseDTO response = departmentService.createDepartment(requestDTO,org);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @GetMapping
    public ResponseEntity<List<CreateDepartmentResponseDTO>>getAllDepartments(@Valid Principal principal){
    	 String email = principal.getName(); 
    	    Long orgId = orgRepo.findByEmail(email)
    	                        .orElseThrow(() -> new ResourceNotFound("Organization not found"))
    	                        .getOrgId();
    	 return ResponseEntity.ok(departmentService.getAllDepartments(orgId));
    }
    
    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDepartment(@PathVariable Long id, Principal principal) {
        String adminEmail = principal.getName();
        departmentService.deleteDepartment(id, adminEmail);
        return ResponseEntity.ok("Department deleted successfully.");
    }
}