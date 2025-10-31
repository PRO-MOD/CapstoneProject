package com.aurionpro.service;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.aurionpro.dto.OrgApprovalResponseDTO;
import com.aurionpro.dto.OrgKycRequestListDTO;
import com.aurionpro.dto.OrgKycUploadRequestDTO;
import com.aurionpro.dto.OrgKycUploadResponseDTO;
import com.aurionpro.entity.KycStatus;
import com.aurionpro.entity.Organization;
import com.aurionpro.entity.User;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.exception.UserApiException;
import com.aurionpro.mapper.OrganizationMapper;
import com.aurionpro.notification.EmailService.EmailService;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.repository.UserRepository;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class OrganizationServiceImpl implements OrganizationService {

	private final OrganizationRepository orgRepo;
	private final UserRepository userRepo;
	private final PasswordEncoder passwordEncoder;
	private final EmailService emailService;
	private final Cloudinary cloudinary;
	private final OrganizationMapper orgMapper;

	@Override
	public OrgKycUploadResponseDTO uploadKycDocument(OrgKycUploadRequestDTO request, MultipartFile kycFile) {
		String emailFromToken = emailService.verifyToken(request.getToken());
		if (!emailFromToken.equals(request.getEmail())) {
			throw new UserApiException(HttpStatus.UNAUTHORIZED, "Token does not match the provided email");
		}
		User user = userRepo.findByUsername(request.getEmail())
				.orElseThrow(() -> new ResourceNotFound("User not found"));
		if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			throw new UserApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
		}
		Organization org = user.getOrganization();
		if (org == null) {
			throw new ResourceNotFound("Organization not linked with this user");
		}
		try {
			var uploadResult = cloudinary.uploader().upload(kycFile.getBytes(), ObjectUtils.asMap("folder",
					"organization_kyc", "public_id", "org_" + org.getOrgId() + "_kyc", "resource_type", "raw"));
			String documentUrl = uploadResult.get("secure_url").toString();
			org.setKycDocumentUrl(documentUrl);
			org.setKycStatus(KycStatus.UPLOADED);
			orgRepo.save(org);
			return new OrgKycUploadResponseDTO(org.getOrgId(), org.getOrgName(), org.getEmail(),
					org.getKycStatus().name(), documentUrl);
		} catch (IOException e) {
			throw new RuntimeException("Failed to upload KYC document", e);
		}
	}

	@Override
	public List<OrgKycRequestListDTO> getPendingKycRequests() {
		return orgRepo.findByKycStatus(KycStatus.UPLOADED).stream().map(orgMapper::toKycRequestListDTO)
				.collect(Collectors.toList());
	}

	@Override
	public List<OrgKycRequestListDTO> getAllKycRequests() {
		return orgRepo.findAll().stream().map(orgMapper::toKycRequestListDTO).collect(Collectors.toList());
	}

	@Override
	public OrgApprovalResponseDTO approveOrganizationById(Long orgId) {
	    Organization org = orgRepo.findById(orgId)
	            .orElseThrow(() -> new ResourceNotFound("Organization not found"));

	    org.setApprovedByBank(true);
	    org.setKycStatus(KycStatus.APPROVED);
	    orgRepo.save(org);

	    try {
	        String subject = "Organization KYC Approved";
	        String content = "<p>Dear " + org.getOrgName() + ",</p>"
	                + "<p>Congratulations! Your KYC has been approved by the bank.</p>"
	                + "<p>You can now log in and start using your account.</p>";
	        emailService.sendHtmlEmail(org.getEmail(), subject, content);
	    } catch (Exception e) {
	        e.printStackTrace();
	        
	    }

	    return orgMapper.toApprovalResponseDTO(org);
	}

	@Override
	public OrgApprovalResponseDTO rejectOrganizationById(Long orgId,String reason) {
	    Organization org = orgRepo.findById(orgId)
	            .orElseThrow(() -> new ResourceNotFound("Organization not found"));

	    org.setApprovedByBank(false);
	    org.setKycStatus(KycStatus.REJECTED);
	    org.setRejectionReason(reason); 
	    orgRepo.save(org);

	    
	    try {
	        String subject = "Action Required: Your Organization KYC has been Rejected";
	        String content = String.format("""
	                <p>Dear %s,</p>
	                <p>We regret to inform you that your KYC submission for the organization has been rejected by the bank.</p>
	                <p><strong>Reason for Rejection:</strong></p>
	                <p style="padding: 10px; border-left: 3px solid #dc3545; background-color: #f8d7da; font-style: italic;">
	                    %s
	                </p>
	                <p>Please log in to your portal, review the reason, and re-upload the correct KYC documents if necessary.</p>
	                <p>If you have any questions, please contact our support team.</p>
	                """, org.getOrgName(), reason); 

	        emailService.sendHtmlEmail(org.getEmail(), subject, content);
	    } catch (Exception e) {
	        e.printStackTrace();
	        
	        System.err.println("Failed to send KYC rejection email to organization: " + org.getEmail());
	    }

	    return orgMapper.toApprovalResponseDTO(org);
	}

}
