package com.aurionpro.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.OrgApprovalResponseDTO;
import com.aurionpro.dto.OrgApprovalUpdateRequestDTO;
import com.aurionpro.dto.OrgKycRequestListDTO;
import com.aurionpro.dto.OrgKycUploadRequestDTO;
import com.aurionpro.dto.OrgRegisterRequestDTO;
import com.aurionpro.dto.OrgRegisterResponseDTO;
import com.aurionpro.entity.Organization;

@Component
public class OrganizationMapper {

    private final ModelMapper modelMapper;

    public OrganizationMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

  
    public Organization toEntityOrganization(OrgRegisterRequestDTO request) {
        return modelMapper.map(request, Organization.class);
    }

    public OrgRegisterResponseDTO toOrgRegisterResponseDTO(Organization org) {
        OrgRegisterResponseDTO dto = new OrgRegisterResponseDTO();
        dto.setOrgId(org.getOrgId());
        dto.setName(org.getOrgName());
        dto.setEmail(org.getEmail());
//        dto.setStatus(org.isVerified() ? "VERIFIED" : "PENDING");
//        dto.setMesssage("Organization registered successfully. Verification email sent to OrgAdmin.");
        return dto;
    }

   
    public Organization toEntity(OrgKycUploadRequestDTO requestDTO) {
        return modelMapper.map(requestDTO, Organization.class);
    }

  
    public OrgApprovalResponseDTO toApprovalResponseDTO(Organization org) {
        OrgApprovalResponseDTO dto = new OrgApprovalResponseDTO();
        dto.setOrgId(org.getOrgId());
        dto.setStatus(org.getKycStatus().name());
        dto.setRemarks("Verified Ready to Login");
        dto.setRejectionReason(org.getRejectionReason());
        return dto;
    }

    public void updateOrgEntityFromDTO(OrgApprovalUpdateRequestDTO updateDTO, Organization org) {
        modelMapper.map(updateDTO, org);
    }

   
    public OrgKycRequestListDTO toKycRequestListDTO(Organization org) {
        OrgKycRequestListDTO dto = new OrgKycRequestListDTO();
        dto.setId(org.getOrgId());
        dto.setOrgName(org.getOrgName());
        dto.setEmail(org.getEmail());
        dto.setStatus(org.getKycStatus().name());
        dto.setKycDocumentUrl(org.getKycDocumentUrl());
        return dto;
    }
}
