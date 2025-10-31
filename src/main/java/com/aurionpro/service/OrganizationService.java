package com.aurionpro.service;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;

import com.aurionpro.dto.OrgApprovalResponseDTO;
import com.aurionpro.dto.OrgKycRequestListDTO;
import com.aurionpro.dto.OrgKycUploadRequestDTO;
import com.aurionpro.dto.OrgKycUploadResponseDTO;

public interface OrganizationService {

    OrgKycUploadResponseDTO uploadKycDocument(OrgKycUploadRequestDTO requestDTO, MultipartFile kycFile);

    List<OrgKycRequestListDTO> getPendingKycRequests();

    List<OrgKycRequestListDTO> getAllKycRequests();

    OrgApprovalResponseDTO approveOrganizationById(Long orgId);

    OrgApprovalResponseDTO rejectOrganizationById(Long orgId,String reason);
}
