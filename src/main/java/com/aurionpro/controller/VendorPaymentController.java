package com.aurionpro.controller;

import java.security.Principal;
import java.util.List;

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

import com.aurionpro.dto.VendorPaymentRequestDTO;
import com.aurionpro.dto.VendorPaymentResponseDTO;
import com.aurionpro.entity.Vendor;
import com.aurionpro.entity.VendorPayment;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.notification.EmailService.EmailService;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.repository.VendorPaymentRepository;
import com.aurionpro.repository.VendorRepository;
import com.aurionpro.service.VendorPaymentService;

import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/vendor-payments")
@RequiredArgsConstructor
public class VendorPaymentController {

	private final VendorPaymentService paymentService;
	private final OrganizationRepository orgRepo;
	private final VendorRepository vendorRepo;
	private final VendorPaymentRepository vendorPaymentRepo;
	

	// Vendor
	@PreAuthorize("hasRole('ROLE_VENDOR')")
	@PostMapping
	public ResponseEntity<VendorPaymentResponseDTO> createPayment(@Valid @RequestBody VendorPaymentRequestDTO dto,
			Principal principal) {

		String email = principal.getName();
		Long vendorId = vendorRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Vendor not found"))
				.getVendorId();

		return ResponseEntity.ok(paymentService.createPaymentRequest(dto, vendorId));
	}

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@GetMapping("/vendor/{vendorId}")
	public ResponseEntity<List<VendorPaymentResponseDTO>> getPaymentsByVendor(@Valid @PathVariable Long vendorId,
			Principal principal) {

		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Client not found")).getOrgId();

		Vendor vendor = vendorRepo.findById(vendorId).orElseThrow(() -> new ResourceNotFound("Vendor not found"));

		if (!vendor.getOrganization().getOrgId().equals(orgId)) {
			throw new SecurityException("Vendor doesnot belong to your org (Client)");
		}

		return ResponseEntity.ok(paymentService.getPaymentsByVendor(vendorId));
	}

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@GetMapping("/{paymentId}")
	public ResponseEntity<VendorPaymentResponseDTO> getPayment(@Valid @PathVariable Long paymentId, Principal principal) {

		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Client not found")).getOrgId();

		VendorPayment vendorPayment = vendorPaymentRepo.findById(paymentId)
				.orElseThrow(() -> new ResourceNotFound("payment not found"));

		if (!vendorPayment.getVendor().getOrganization().getOrgId().equals(orgId)) {
			throw new SecurityException("payment doesnot belong to org");
		}

		return ResponseEntity.ok(paymentService.getPaymentById(paymentId));
	}

	// Org endpoints
	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@PutMapping("/org/approve/{paymentId}")
	public ResponseEntity<VendorPaymentResponseDTO> orgApprove(@Valid @PathVariable Long paymentId, Principal principal) {

		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Client not found")).getOrgId();

		VendorPayment vendorPayment = vendorPaymentRepo.findById(paymentId)
				.orElseThrow(() -> new ResourceNotFound("payment not found"));

		if (!vendorPayment.getVendor().getOrganization().getOrgId().equals(orgId)) {
			throw new SecurityException("payment doesnot belong to org");
		}

		return ResponseEntity.ok(paymentService.orgApproveRequest(paymentId));
	}

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@PutMapping("/org/reject/{paymentId}")
	public ResponseEntity<VendorPaymentResponseDTO> orgReject(@Valid @PathVariable Long paymentId, @RequestParam String reason,
			Principal principal) {

		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Client not found")).getOrgId();

		VendorPayment vendorPayment = vendorPaymentRepo.findById(paymentId)
				.orElseThrow(() -> new ResourceNotFound("payment not found"));

		if (!vendorPayment.getVendor().getOrganization().getOrgId().equals(orgId)) {
			throw new SecurityException("payment doesnot belong to org");
		}

		return ResponseEntity.ok(paymentService.orgRejectRequest(paymentId, reason));
	}

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@GetMapping
	public ResponseEntity<List<VendorPaymentResponseDTO>> orgGetAll(@Valid Principal principal) {
		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();

		return ResponseEntity.ok(paymentService.getAllRequestsForOrg(orgId));
	}

	@PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
	@GetMapping("/bank/pending")
	public ResponseEntity<List<VendorPaymentResponseDTO>> bankGetPending() {
		return ResponseEntity.ok(paymentService.getAllPendingRequestsForBank());
	}

	@PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
	@PutMapping("/bank/approve/{paymentId}")
	public ResponseEntity<VendorPaymentResponseDTO> bankApprove(@Valid @PathVariable Long paymentId) {
		return ResponseEntity.ok(paymentService.bankApproveRequest(paymentId));
	}

	@PreAuthorize("hasRole('ROLE_BANK_ADMIN')")
	@PutMapping("/bank/reject/{paymentId}")
	public ResponseEntity<VendorPaymentResponseDTO> bankReject(@Valid @PathVariable Long paymentId,
			@RequestParam String reason) {
		return ResponseEntity.ok(paymentService.bankRejectRequest(paymentId, reason));
	}

	
	@PreAuthorize("hasRole('ROLE_VENDOR')")
	@GetMapping("/my")
	public ResponseEntity<List<VendorPaymentResponseDTO>> getMyPayments(@Valid Principal principal) {

	    String email = principal.getName();

	    Long vendorId = vendorRepo.findByEmail(email)
	            .orElseThrow(() -> new ResourceNotFound("Vendor not found"))
	            .getVendorId();

	    return ResponseEntity.ok(paymentService.getPaymentsByVendor(vendorId));
	}
	
}
