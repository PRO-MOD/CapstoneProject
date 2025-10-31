package com.aurionpro.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.dto.ConcernDetailResponseDTO;
import com.aurionpro.dto.RaiseConcernRequestDTO;
import com.aurionpro.dto.RaiseConcernResponseDTO;
import com.aurionpro.entity.ConcernStatus;
import com.aurionpro.entity.Employee;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.repository.EmployeeRepository;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.service.ConcernService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/concerns")
@RequiredArgsConstructor
public class ConcernController {

    private final ConcernService concernService;
    private final OrganizationRepository orgRepo;
    private final EmployeeRepository empRepo;

    @PreAuthorize("hasRole('ROLE_EMPLOYEE')")
    @PostMapping
    public ResponseEntity<RaiseConcernResponseDTO> raiseConcern(@Valid @RequestBody RaiseConcernRequestDTO requestDTO, Principal principal) {
        String email = principal.getName();
        Long empId = empRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"))
                .getEmpId();

        RaiseConcernResponseDTO response = concernService.raiseConcern(requestDTO, empId);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @GetMapping
    public ResponseEntity<List<ConcernDetailResponseDTO>> getAllConcerns(@Valid Principal principal) {
        String email = principal.getName();
        Long orgId = orgRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"))
                .getOrgId();

        List<ConcernDetailResponseDTO> concerns = concernService.getConcernsByOrganization(orgId);
        return ResponseEntity.ok(concerns);
    }

    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<ConcernDetailResponseDTO>> getConcernsByEmployee(@Valid @PathVariable Long employeeId, Principal principal) {
        Employee emp = empRepo.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFound("Employee not Found with id " + employeeId));

        String email = principal.getName();
        Long orgId = orgRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("Organization not found"))
                .getOrgId();

        if (!emp.getOrganization().getOrgId().equals(orgId)) {
            throw new SecurityException("Employee does not belong to your organization");
        }

        List<ConcernDetailResponseDTO> concerns = concernService.getConcernsByEmployee(employeeId);
        return ResponseEntity.ok(concerns);
    }

    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ConcernDetailResponseDTO>> getConcernsByStatus(@Valid @PathVariable ConcernStatus status) {
        List<ConcernDetailResponseDTO> concerns = concernService.getConcernsByStatus(status);
        return ResponseEntity.ok(concerns);
    }
    
    
    @PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
    @PutMapping("/update/{concernId}")
    public ResponseEntity<RaiseConcernResponseDTO> updateConcernStatus(
            @PathVariable Long concernId,
            @RequestParam("status") ConcernStatus status,
            @RequestParam("reason") String reason) {
        
        RaiseConcernResponseDTO response = concernService.updateConcernStatus(concernId, status, reason);
        return ResponseEntity.ok(response);
    }
    
    
    @PreAuthorize("hasRole('ROLE_EMPLOYEE')")
    @GetMapping("/employee")
    public ResponseEntity<List<ConcernDetailResponseDTO>> getConcernsForCurrentUser(Principal principal) {
        String email = principal.getName();
        Long empId = empRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"))
                .getEmpId();

        List<ConcernDetailResponseDTO> concerns = concernService.getConcernsByEmployee(empId);
        return ResponseEntity.ok(concerns);
    }
}
