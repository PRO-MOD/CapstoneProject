package com.aurionpro.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.aurionpro.dto.ClientInvoiceRequestDTO;
import com.aurionpro.dto.ClientInvoiceResponseDTO;
import com.aurionpro.entity.Client;
import com.aurionpro.entity.ClientInvoice;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.repository.ClientInvoiceRepository;
import com.aurionpro.repository.ClientRepository;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.service.ClientInvoiceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class ClientInvoiceController {

	private final ClientInvoiceService invoiceService;
	private final OrganizationRepository orgRepo;
	private final ClientInvoiceRepository clientInvoiceRepo;
	private final ClientRepository clientRepo;

	
	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@PostMapping("/request")
	public ResponseEntity<ClientInvoiceResponseDTO> createInvoiceRequest(
			@Valid
			@RequestBody ClientInvoiceRequestDTO dto,
			Principal principal) {

		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();

		return ResponseEntity.ok(invoiceService.createInvoiceRequest(dto, orgId));
	}

	
	@PreAuthorize("hasRole('ROLE_CLIENT')")
	@PutMapping("/approve/{invoiceId}")
	public ResponseEntity<ClientInvoiceResponseDTO> approveInvoice(
			@Valid
			@PathVariable Long invoiceId,
			Principal principal) {

		String email = principal.getName();
		Long clientId = clientRepo.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFound("Client not found"))
				.getClientId();

		ClientInvoice invoice = clientInvoiceRepo.findById(invoiceId)
				.orElseThrow(() -> new ResourceNotFound("Invoice not found"));

		if (!invoice.getClient().getClientId().equals(clientId)) {
			throw new SecurityException("Invoice does not belong to your client account.");
		}

		return ResponseEntity.ok(invoiceService.approveInvoice(invoiceId));
	}

	
	@PreAuthorize("hasRole('ROLE_CLIENT')")
	@PutMapping("/reject/{invoiceId}")
	public ResponseEntity<ClientInvoiceResponseDTO> rejectInvoice(
			@Valid
			@PathVariable Long invoiceId,
			@RequestParam(name = "reason", required = false) String reason,
			Principal principal) {

		String email = principal.getName();
		Long clientId = clientRepo.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFound("Client not found"))
				.getClientId();

		ClientInvoice invoice = clientInvoiceRepo.findById(invoiceId)
				.orElseThrow(() -> new ResourceNotFound("Invoice not found"));

		if (!invoice.getClient().getClientId().equals(clientId)) {
			throw new SecurityException("Invoice does not belong to your client account.");
		}

		return ResponseEntity.ok(invoiceService.rejectInvoice(invoiceId, reason));
	}

	
	@PreAuthorize("hasRole('ROLE_CLIENT')")
	@GetMapping("/client")
	public ResponseEntity<List<ClientInvoiceResponseDTO>> getInvoicesForClient( @Valid Principal principal) {
		String email = principal.getName();
		Long clientId = clientRepo.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFound("Client not found"))
				.getClientId();

		return ResponseEntity.ok(invoiceService.getInvoicesByClient(clientId));
	}

	
	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@GetMapping("/{invoiceId}")
	public ResponseEntity<ClientInvoiceResponseDTO> getInvoice(
			@Valid
			@PathVariable Long invoiceId,
			Principal principal) {

		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();

		ClientInvoice invoice = clientInvoiceRepo.findById(invoiceId)
				.orElseThrow(() -> new ResourceNotFound("Invoice not found"));

		if (!invoice.getOrganization().getOrgId().equals(orgId)) {
			throw new SecurityException("Invoice does not belong to your organization.");
		}

		return ResponseEntity.ok(invoiceService.getInvoiceById(invoiceId));
	}


	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@GetMapping
	public ResponseEntity<List<ClientInvoiceResponseDTO>> getInvoicesByOrg(@Valid Principal principal) {

		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();

		return ResponseEntity.ok(invoiceService.getInvoicesByOrg(orgId));
	}

	
	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@GetMapping("/client/{clientId}")
	public ResponseEntity<List<ClientInvoiceResponseDTO>> getInvoicesByClient(
			@Valid
			@PathVariable Long clientId,
			Principal principal) {

		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();

		Client client = clientRepo.findById(clientId)
				.orElseThrow(() -> new ResourceNotFound("Client not found"));

		if (!client.getOrganization().getOrgId().equals(orgId)) {
			throw new SecurityException("Client does not belong to your organization.");
		}

		return ResponseEntity.ok(invoiceService.getInvoicesByClient(clientId));
	}
}
