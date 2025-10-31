package com.aurionpro.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.aurionpro.dto.BulkEmployeeUploadResponseDTO;
import com.aurionpro.dto.EmployeeBankApprovalDTO;
import com.aurionpro.dto.EmployeeKycUploadRequestDTO;
import com.aurionpro.dto.EmployeeKycUploadResponseDTO;
import com.aurionpro.entity.Organization;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.service.EmployeeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final OrganizationRepository orgRepo;

    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EmployeeKycUploadResponseDTO> createEmployee(
    		
            @RequestPart("request") EmployeeKycUploadRequestDTO dto,
            @RequestPart(value = "kycFile") MultipartFile kycFile,Principal principal) {
    	
    	String email = principal.getName(); 
	    Organization org = orgRepo.findByEmail(email)
	                        .orElseThrow(() -> new ResourceNotFound("Organization not found"));
	                        

        EmployeeKycUploadResponseDTO response = employeeService.createEmployee(dto, kycFile,org);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    
    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @PostMapping(value = "/bulk-upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BulkEmployeeUploadResponseDTO> bulkCreateEmployees(
            @RequestParam("csvFile") MultipartFile csvFile,
            @RequestParam("zipFile") MultipartFile zipFile,
            Principal principal) {
        
        String email = principal.getName(); 
	    Organization org = orgRepo.findByEmail(email)
	                        .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        BulkEmployeeUploadResponseDTO response = employeeService.bulkCreateEmployees(csvFile, zipFile, org);
        
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    
    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @GetMapping
    public ResponseEntity<List<EmployeeKycUploadResponseDTO>> getAllEmployeesByOrg(@Valid Principal principal) {
    	String email = principal.getName(); 
	    Long orgId = orgRepo.findByEmail(email)
	                        .orElseThrow(() -> new ResourceNotFound("Organization not found"))
	                        .getOrgId();
    	
        List<EmployeeKycUploadResponseDTO> employees = employeeService.getEmployeesByOrganization(orgId);
        return ResponseEntity.ok(employees);
    }
    
    @PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
    @GetMapping("/pending/{orgId}")
    public ResponseEntity<List<EmployeeKycUploadResponseDTO>> getPendingKyc(@Valid @PathVariable Long orgId) {
        return ResponseEntity.ok(employeeService.getPendingKycRequests(orgId));
    }

    
    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @GetMapping("/pending")
    public ResponseEntity<List<EmployeeKycUploadResponseDTO>> getPendingKycEmployees(@Valid Principal principal) {
    	
    	String email = principal.getName(); 
	    Long orgId = orgRepo.findByEmail(email)
	                        .orElseThrow(() -> new ResourceNotFound("Organization not found"))
	                        .getOrgId();
    	
        return ResponseEntity.ok(employeeService.getPendingKycRequests(orgId));
    }
    
    
    @PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
    @GetMapping("/all/{orgId}")
    public ResponseEntity<List<EmployeeKycUploadResponseDTO>> getAllKyc(@Valid @PathVariable Long orgId) {
        return ResponseEntity.ok(employeeService.getAllKycRequests(orgId));
    }

    @PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
    @PutMapping("/approve/{empId}")
    public ResponseEntity<EmployeeBankApprovalDTO> approveEmployee(@Valid @PathVariable Long empId) {
    	EmployeeBankApprovalDTO response = employeeService.approveEmployeeKyc(empId);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
    @PutMapping("/reject/{empId}")
    public ResponseEntity<EmployeeKycUploadResponseDTO> rejectEmployee(@Valid @PathVariable Long empId,
    		 @RequestBody Map<String, String> payload) {
    	   String reason = payload.get("reason");
        EmployeeKycUploadResponseDTO response = employeeService.rejectEmployeeKyc(empId,reason);
        return ResponseEntity.ok(response);
    }
    
    @PreAuthorize("hasAnyRole('ROLE_ORG_ADMIN', 'ROLE_BANK_ADMIN')")
    @GetMapping("/{empId}")
    public ResponseEntity<EmployeeKycUploadResponseDTO> getEmployeeById(
    		@Valid
            @PathVariable Long empId,
            Principal principal) {

        EmployeeKycUploadResponseDTO response = employeeService.getEmployeeById(empId, principal);
        return ResponseEntity.ok(response);
    }
    
    
    
//    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
//    @PutMapping(value = "/update/{empId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    public ResponseEntity<EmployeeKycUploadResponseDTO> updateEmployee(
//            @PathVariable Long empId,
//            @RequestPart("request") EmployeeKycUploadRequestDTO dto,
//            @RequestPart(value = "kycFile", required = false) MultipartFile kycFile,
//            Principal principal) {
//
//        String email = principal.getName(); 
//        Organization org = orgRepo.findByEmail(email)
//                            .orElseThrow(() -> new ResourceNotFound("Organization not found"));
//
//        EmployeeKycUploadResponseDTO response = employeeService.updateEmployee(empId, dto, kycFile, org);
//        return ResponseEntity.ok(response);
//    }


    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @DeleteMapping("/delete/{empId}")
    public ResponseEntity<String> deleteEmployee(@PathVariable Long empId, Principal principal) {
       
        employeeService.deleteEmployee(empId, principal);
        
        return ResponseEntity.ok("Employee deleted successfully.");
    }


    
}
