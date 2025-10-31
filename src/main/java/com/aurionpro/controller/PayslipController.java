package com.aurionpro.controller;

import java.io.ByteArrayInputStream;
import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.dto.PayslipResponseDTO;
import com.aurionpro.entity.Organization;
import com.aurionpro.entity.PayrollEntry;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.repository.EmployeeRepository;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.repository.PayrollEntryRepository;
import com.aurionpro.service.PayslipService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payslips")
public class PayslipController {

    private final PayslipService payslipService;
    private final EmployeeRepository empRepo;
    private final OrganizationRepository orgRepo;
    private final PayrollEntryRepository payrollEntryRepository;

    public PayslipController(PayslipService payslipService, EmployeeRepository empRepo,OrganizationRepository orgRepo,PayrollEntryRepository payrollEntryRepository) {
        this.payslipService = payslipService;
        this.empRepo = empRepo;
        this.orgRepo=orgRepo;
        this.payrollEntryRepository= payrollEntryRepository;
    }

    @PreAuthorize("hasAnyRole('ROLE_ORG_ADMIN', 'ROLE_EMPLOYEE')")
    @GetMapping("/employee")
    public ResponseEntity<List<PayslipResponseDTO>> getPayslipsByEmployee(@Valid Principal principal) {
        String email = principal.getName();
        Long empId = empRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"))
                .getEmpId();
        List<PayslipResponseDTO> payslips = payslipService.getPayslipsByEmployee(empId);
        return ResponseEntity.ok(payslips);
    }

    @PreAuthorize("hasAnyRole('ROLE_ORG_ADMIN', 'ROLE_EMPLOYEE')")
    @GetMapping("/employee/{year}/{month}")
    public ResponseEntity<PayslipResponseDTO> getPayslipByMonth(
    		@Valid
            Principal principal,
            @PathVariable int year,
            @PathVariable int month) {

        String email = principal.getName();
        Long empId = empRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"))
                .getEmpId();

        PayslipResponseDTO payslip = payslipService.getPayslipByYearAndMonth(empId, year, month);
        return ResponseEntity.ok(payslip);
    }

    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @GetMapping("/{payrollEntryId}")
    public ResponseEntity<PayslipResponseDTO> getPayslipByEntryId(@Valid @PathVariable Long payrollEntryId,Principal principal) {
    	
    	String email = principal.getName();

        Organization org = orgRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"));

        Long orgId = org.getOrgId();

        PayrollEntry roll=payrollEntryRepository.findById(payrollEntryId).orElseThrow(()->new ResourceNotFound("Pay roll entry doesnot exits with id "+payrollEntryId));

      
        if (!roll.getPayrollRun().getOrganization().getOrgId().equals(orgId)) {
            throw new SecurityException("You are not authorized to view payslip of another organization");
        }

    	
        PayslipResponseDTO payslip = payslipService.getPayslipByEntryId(payrollEntryId);
        return ResponseEntity.ok(payslip);
    }
    
    
    @PreAuthorize("hasRole('ROLE_EMPLOYEE')")
    @GetMapping("/employee/{year}/{month}/pdf")
    public ResponseEntity<byte[]> downloadPayslipPdf(
    		@Valid
            Principal principal,
            @PathVariable int year,
            @PathVariable int month) {

        String email = principal.getName();
        Long empId = empRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"))
                .getEmpId();

       
        ByteArrayInputStream pdfStream = payslipService.generateAndSendPayslipPdf(empId, year, month);
        byte[] pdfBytes;
        try {
            pdfBytes = pdfStream.readAllBytes();
        } catch (Exception e) {
            throw new RuntimeException("Failed to read PDF bytes: " + e.getMessage());
        }

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=payslip_" + year + "_" + month + ".pdf")
                .contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
