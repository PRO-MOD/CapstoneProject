package com.aurionpro.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.dto.VendorRegisterRequestDTO;
import com.aurionpro.dto.VendorRegisterResponseDTO;
import com.aurionpro.entity.Vendor;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.repository.VendorRepository;
import com.aurionpro.service.VendorService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/vendors")
@RequiredArgsConstructor
public class VendorController {

	private final VendorService vendorService;
	private final OrganizationRepository orgRepo;
	private final VendorRepository vendorRepo;

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@PostMapping("/register")
	public ResponseEntity<VendorRegisterResponseDTO> registerVendor(@Valid @RequestBody VendorRegisterRequestDTO dto,
			Principal principal) {
		
		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();
		
		return ResponseEntity.ok(vendorService.registerVendor(dto, orgId));
	}

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@GetMapping()
	public ResponseEntity<List<VendorRegisterResponseDTO>> getAllVendors(@Valid Principal principal) {
		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();
		
		
		return ResponseEntity.ok(vendorService.getAllVendors(orgId));
	}

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@GetMapping("/{vendorId}")
	public ResponseEntity<VendorRegisterResponseDTO> getVendor(@Valid @PathVariable Long vendorId,Principal principal) {
		
		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();

		Vendor vendor = vendorRepo.findById(vendorId).orElseThrow(() -> new ResourceNotFound("Vendor not found"));

		if (!vendor.getOrganization().getOrgId().equals(orgId)) {
			throw new SecurityException("Vendor doesnot belong to your Org");
		}
		
		return ResponseEntity.ok(vendorService.getVendorById(vendorId));
	}

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@PutMapping("/{vendorId}")
	public ResponseEntity<VendorRegisterResponseDTO> updateVendor(@Valid @PathVariable Long vendorId,
			@Valid @RequestBody VendorRegisterRequestDTO dto,Principal principal) {
		
		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();

		Vendor vendor = vendorRepo.findById(vendorId).orElseThrow(() -> new ResourceNotFound("Vendor not found"));

		if (!vendor.getOrganization().getOrgId().equals(orgId)) {
			throw new SecurityException("Vendor doesnot belong to your Org");
		}
		
		return ResponseEntity.ok(vendorService.updateVendor(vendorId, dto));
	}

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@DeleteMapping("/{vendorId}")
	public ResponseEntity<Void> deleteVendor(@Valid @PathVariable Long vendorId,Principal principal) {
		
		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();

		Vendor vendor = vendorRepo.findById(vendorId).orElseThrow(() -> new ResourceNotFound("Vendor not found"));

		if (!vendor.getOrganization().getOrgId().equals(orgId)) {
			throw new SecurityException("Vendor doesnot belong to your Org");
		}
		
		vendorService.deleteVendor(vendorId);
		return ResponseEntity.noContent().build();
	}
}
