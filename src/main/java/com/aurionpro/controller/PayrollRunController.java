package com.aurionpro.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.dto.PayrollRunRequestDTO;
import com.aurionpro.dto.PayrollRunResponseDTO;
import com.aurionpro.entity.Organization;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.repository.PayrollRunRepository;
import com.aurionpro.service.PayrollService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payroll-runs")
@RequiredArgsConstructor
public class PayrollRunController {

    private final PayrollService payrollService;
    private final OrganizationRepository orgRepo;
    private final PayrollRunRepository payrollrun;

    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @PostMapping
    public ResponseEntity<PayrollRunResponseDTO> createPayrollRun(@Valid @RequestBody PayrollRunRequestDTO requestDTO,Principal principal) {
    	

    	String email = principal.getName(); 
	    Organization org = orgRepo.findByEmail(email)
	                        .orElseThrow(() -> new ResourceNotFound("Organization not found"));
    	
        PayrollRunResponseDTO response = payrollService.createPayrollRun(requestDTO,org);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('ROLE_ORG_ADMIN', 'ROLE_BANK_ADMIN')")
    @GetMapping("/{payrollRunId}")
    public ResponseEntity<PayrollRunResponseDTO> getPayrollRunById(
            @PathVariable Long payrollRunId,
            Principal principal) {
        PayrollRunResponseDTO response = payrollService.getPayrollRunById(payrollRunId, principal);
        return ResponseEntity.ok(response);
    }


   
     

    @PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
    @GetMapping("/organization/{organizationId}")
    public ResponseEntity<List<PayrollRunResponseDTO>> getAllPayrollRunsByOrganization(@Valid @PathVariable Long organizationId) {
        List<PayrollRunResponseDTO> runs = payrollService.getAllPayrollRunsByOrganization(organizationId);
        return new ResponseEntity<>(runs, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
    @GetMapping("/pending/{organizationId}")
    public ResponseEntity<List<PayrollRunResponseDTO>> getPendingPayrolls(@Valid @PathVariable Long organizationId) {
        List<PayrollRunResponseDTO> runs = payrollService.getPendingPayrollsByOrganization(organizationId);
        return new ResponseEntity<>(runs, HttpStatus.OK);
    }
    
    
    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @GetMapping("/pending")
    public ResponseEntity<List<PayrollRunResponseDTO>> getPendingPayrollsOrganization(@Valid Principal principal) {
    	
    	String email = principal.getName(); 
	    Long orgId = orgRepo.findByEmail(email)
	                        .orElseThrow(() -> new ResourceNotFound("Organization not found"))
	                        .getOrgId();
        List<PayrollRunResponseDTO> runs = payrollService.getPendingPayrollsByOrganization(orgId);
        return new ResponseEntity<>(runs, HttpStatus.OK);
    }


    @PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
    @PostMapping("/{payrollRunId}/approve")
    public ResponseEntity<String> approvePayrollRun(@Valid @PathVariable Long payrollRunId) {
        payrollService.approvePayrollRun(payrollRunId);
        return new ResponseEntity<>("Payroll Run approved successfully!", HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
    @PostMapping("/{payrollRunId}/reject")
    public ResponseEntity<String> rejectPayrollRun(@Valid @PathVariable Long payrollRunId,
    		 @RequestBody Map<String, String> payload) {
    	 String reason = payload.get("reason");
    	 if (reason == null || reason.isBlank()) {
             return new ResponseEntity<>("Rejection reason cannot be empty.", HttpStatus.BAD_REQUEST);
         }
        payrollService.rejectPayrollRun(payrollRunId,reason);
        return new ResponseEntity<>("Payroll Run rejected successfully!", HttpStatus.OK);
    }
    
    
    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @GetMapping
    public ResponseEntity<List<PayrollRunResponseDTO>> getAllPayrollRuns(@Valid Principal principal) {

    	String email = principal.getName(); 
	    Organization org = orgRepo.findByEmail(email)
	                        .orElseThrow(() -> new ResourceNotFound("Organization not found"));
    	
        List<PayrollRunResponseDTO> runs = payrollService.getAllPayrollRunsByOrganization(org.getOrgId());
        return new ResponseEntity<>(runs, HttpStatus.OK);
    }
}
