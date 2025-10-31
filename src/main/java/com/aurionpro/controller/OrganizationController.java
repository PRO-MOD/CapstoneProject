package com.aurionpro.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.aurionpro.dto.OrgApprovalResponseDTO;
import com.aurionpro.dto.OrgKycRequestListDTO;
import com.aurionpro.dto.OrgKycUploadRequestDTO;
import com.aurionpro.dto.OrgKycUploadResponseDTO;
import com.aurionpro.service.OrganizationService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/organizations")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;

 
    @PostMapping(value = "/upload-kyc", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<OrgKycUploadResponseDTO> uploadKyc(
    		@Valid
            @RequestPart("kycFile") MultipartFile kycFile,
            @RequestPart("request") OrgKycUploadRequestDTO requestDTO,
            HttpServletRequest httpRequest) {

        OrgKycUploadResponseDTO response = organizationService.uploadKycDocument(requestDTO, kycFile);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

  
    
    @PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
    @GetMapping("/pending-requests")
    public ResponseEntity<List<OrgKycRequestListDTO>> getPendingRequests() {
        return ResponseEntity.ok(organizationService.getPendingKycRequests());
    }

   
    @PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
    @GetMapping("/all-requests")
    public ResponseEntity<List<OrgKycRequestListDTO>> getAllRequests() {
        return ResponseEntity.ok(organizationService.getAllKycRequests());
    }

    
    @PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
    @PostMapping("/approve/{orgId}")
    public ResponseEntity<OrgApprovalResponseDTO> approveKycById(
    		@Valid
            @PathVariable Long orgId) {

        OrgApprovalResponseDTO response = organizationService.approveOrganizationById(orgId);
        return ResponseEntity.ok(response);
    }

    
    @PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
    @PostMapping("/reject/{orgId}")
    public ResponseEntity<OrgApprovalResponseDTO> rejectKycById(
    		@Valid
            @PathVariable Long orgId,
            @RequestBody Map<String, String> payload)  {
    	
    	 String reason = payload.get("reason");

        OrgApprovalResponseDTO response = organizationService.rejectOrganizationById(orgId,reason);
        return ResponseEntity.ok(response);
    }
}
