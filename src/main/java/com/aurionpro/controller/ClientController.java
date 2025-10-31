package com.aurionpro.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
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

import com.aurionpro.dto.ClientRegisterRequestDTO;
import com.aurionpro.dto.ClientRegisterResponseDTO;
import com.aurionpro.entity.Client;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.repository.ClientRepository;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.service.ClientService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

	private final ClientService clientService;
	private final OrganizationRepository orgRepo;
	private final ClientRepository clientRepo;

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@PostMapping("/register")
	public ResponseEntity<ClientRegisterResponseDTO> registerClientMethod(@Valid @RequestBody ClientRegisterRequestDTO dto,
			Principal principal) {
		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();

		ClientRegisterResponseDTO response = clientService.registerClient(dto, orgId);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@GetMapping
	public ResponseEntity<List<ClientRegisterResponseDTO>> getAllClients(@Valid Principal principal) {
		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();
		List<ClientRegisterResponseDTO> responses = clientService.getAllClients(orgId);

		return ResponseEntity.ok(responses);
	}

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@GetMapping("/{clientId}")
	public ResponseEntity<ClientRegisterResponseDTO> getClientById(@Valid @PathVariable Long clientId, Principal principal) {
		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();

		Client client = clientRepo.findById(clientId).orElseThrow(() -> new ResourceNotFound("Client not found"));

		if (!client.getOrganization().getOrgId().equals(orgId)) {
			throw new SecurityException("Client doesnot belong to your Org");
		}

		ClientRegisterResponseDTO response = clientService.getClientById(clientId, orgId);
		return ResponseEntity.ok(response);
	}

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@PutMapping("/{clientId}")
	public ResponseEntity<ClientRegisterResponseDTO> updateClient(@Valid @PathVariable Long clientId,
			@RequestBody ClientRegisterRequestDTO dto, Principal principal) {
		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();

		Client client = clientRepo.findById(clientId).orElseThrow(() -> new ResourceNotFound("Client not found"));

		if (!client.getOrganization().getOrgId().equals(orgId)) {
			throw new SecurityException("Client doesnot belong to your Org");
		}

		ClientRegisterResponseDTO response = clientService.updateClient(clientId, dto, orgId);

		return ResponseEntity.ok(response);
	}

	@PreAuthorize("hasRole('ROLE_ORG_ADMIN')")
	@DeleteMapping("/{clientId}")
	public ResponseEntity<Void> deleteClient(@Valid @PathVariable Long clientId, Principal principal) {
		String email = principal.getName();
		Long orgId = orgRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFound("Organization not found"))
				.getOrgId();

		Client client = clientRepo.findById(clientId).orElseThrow(() -> new ResourceNotFound("Client not found"));

		if (!client.getOrganization().getOrgId().equals(orgId)) {
			throw new SecurityException("Client doesnot belong to your Org");
		}

		clientService.deleteClient(clientId, orgId);
		return ResponseEntity.noContent().build();

	}
}
