package com.aurionpro.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.dto.PayrollEntryResponseDTO;
import com.aurionpro.dto.PayrollEntryUpdateRequestDTO;
import com.aurionpro.entity.Employee;
import com.aurionpro.entity.Organization;
import com.aurionpro.entity.PayrollEntry;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.repository.EmployeeRepository;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.repository.PayrollEntryRepository;
import com.aurionpro.service.PayrollEntryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payroll-entries")
@RequiredArgsConstructor
public class PayrollEntryController {

    private final PayrollEntryService payrollEntryService;
    private final OrganizationRepository orgRepo;
    private final EmployeeRepository empRepo;
    private final PayrollEntryRepository payrollEntryRepo;
  
    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @PutMapping("/{entryId}")
    public ResponseEntity<PayrollEntryResponseDTO> updatePayrollEntry(
    		@Valid
            @PathVariable Long entryId,
            @RequestBody PayrollEntryUpdateRequestDTO requestDTO,
            Principal principal) {

        String email = principal.getName();

        Organization org = orgRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        Long orgId = org.getOrgId();
        
        
        PayrollEntry entry = payrollEntryRepo.findById(entryId)
                .orElseThrow(() -> new ResourceNotFound("Payroll Entry not found"));

        
        if (!entry.getEmployee().getOrganization().getOrgId().equals(orgId)) {
            throw new SecurityException("You are not authorized to modify entries of another organization");
        }


        Employee newEmp = empRepo.findById(requestDTO.getEmpId())
                .orElseThrow(() -> new ResourceNotFound("Employee not found"));

        if (!newEmp.getOrganization().getOrgId().equals(orgId)) {
            throw new SecurityException("Cannot assign payroll entry to an employee from another organization");
        }


        PayrollEntryResponseDTO response = payrollEntryService.updatePayrollEntry(entryId, requestDTO);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

 
    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @GetMapping("/by-payroll-run/{payrollRunId}")
    public ResponseEntity<List<PayrollEntryResponseDTO>> getEntriesByPayrollRunId(
    		@Valid
            @PathVariable Long payrollRunId,
            Principal principal) {

        String email = principal.getName();

        Organization org = orgRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        Long orgId = org.getOrgId();

      
        if (!payrollEntryService.belongsToOrganization(payrollRunId, orgId)) {
            throw new SecurityException("You are not authorized to access payroll runs of another organization");
        }

        List<PayrollEntryResponseDTO> entries = payrollEntryService.getEntriesByPayrollRunId(payrollRunId);
        return new ResponseEntity<>(entries, HttpStatus.OK);
    }

 
    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @GetMapping("/by-employee/{employeeId}")
    public ResponseEntity<List<PayrollEntryResponseDTO>> getEntriesByEmployeeId(
    		@Valid
            @PathVariable Long employeeId,
            Principal principal) {

        String email = principal.getName();

        Organization org = orgRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        Long orgId = org.getOrgId();

        Employee emp = empRepo.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"));

      
        if (!emp.getOrganization().getOrgId().equals(orgId)) {
            throw new SecurityException("You are not authorized to view entries of another organization");
        }

        List<PayrollEntryResponseDTO> entries = payrollEntryService.getEntriesByEmployeeId(employeeId);
        return new ResponseEntity<>(entries, HttpStatus.OK);
    }

   
   
}
