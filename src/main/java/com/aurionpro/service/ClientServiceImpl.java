package com.aurionpro.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.aurionpro.dto.ClientRegisterRequestDTO;
import com.aurionpro.dto.ClientRegisterResponseDTO;
import com.aurionpro.entity.Client;
import com.aurionpro.entity.Organization;
import com.aurionpro.entity.Role;
import com.aurionpro.entity.User;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.exception.UserApiException;
import com.aurionpro.mapper.ClientMapper;
import com.aurionpro.notification.EmailService.EmailService;
import com.aurionpro.repository.ClientRepository;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.repository.RoleRepository;
import com.aurionpro.repository.UserRepository;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

	private final ClientRepository clientRepository;
	private final OrganizationRepository organizationRepository;
	private final ClientMapper clientMapper;
	private final PasswordEncoder passwordEncoder;
	private final RoleRepository roleRepo;
	private final UserRepository userRepo;
	private final EmailService emailService;

	@Override
	public ClientRegisterResponseDTO registerClient(ClientRegisterRequestDTO dto, Long orgId) {
		
		if (clientRepository.existsByEmail(dto.getEmail())) {
			throw new UserApiException(HttpStatus.CONFLICT, "A client with this email address already exists.");
		}
        if (userRepo.existsByusername(dto.getEmail())) {
            throw new UserApiException(HttpStatus.CONFLICT, "This email address is already registered in the system (possibly as an employee or vendor). Please use a different email.");
        }
		
		Organization organization = organizationRepository.findById(orgId)
				.orElseThrow(() -> new ResourceNotFound("Organization not found with id: " + orgId));

		Client client = clientMapper.toEntity(dto);
		client.setOrganization(organization);

		Client savedClient = clientRepository.save(client);

		Role clientRole = roleRepo.findByRoleName("ROLE_CLIENT")
				.orElseThrow(() -> new ResourceNotFound("CLIENT role not found"));

		User user = new User();
		user.setUsername(dto.getEmail());
		user.setPassword(passwordEncoder.encode(dto.getPassword()));
		user.setEnabled(true);
		user.getRoles().add(clientRole);
		user.setClient(savedClient);

		User savedUser = userRepo.save(user);

		savedClient.setUser(savedUser);
		clientRepository.save(savedClient);

		ClientRegisterResponseDTO resp = clientMapper.toResponseDTO(savedClient);
		resp.setPhoneNumber(dto.getPhoneNumber());
		resp.setPassword(dto.getPassword());
		resp.setActive(true);

		try {
			String subject = "Your Client Portal Login Credentials";
			String body = "<p>Dear " + savedClient.getClientName() + ",</p>"
					+ "<p>Your client account has been successfully created under <b>" + organization.getOrgName()
					+ "</b>.</p>" + "<p>Here are your login credentials:</p>" + "<ul>" + "<li><b>Username:</b> "
					+ dto.getEmail() + "</li>" + "<li><b>Password:</b> " + dto.getPassword() + "</li>" + "</ul>"
					+ "<p>You can now log in to the client portal using the above credentials.</p>"
					+ "<p>Thank you,<br/>" + organization.getOrgName() + " Team</p>";

			emailService.sendHtmlEmail(dto.getEmail(), subject, body);
		} catch (MessagingException e) {
			e.printStackTrace();
			throw new RuntimeException("Failed to send credentials email: " + e.getMessage());
		}

		return resp;
	}

	@Override
	public List<ClientRegisterResponseDTO> getAllClients(Long orgId) {
		return clientRepository.findByOrganizationOrgId(orgId).stream().map(clientMapper::toResponseDTO)
				.toList();
	}

	@Override
	public ClientRegisterResponseDTO getClientById(Long clientId, Long orgId) {
		Client client = clientRepository.findByClientIdAndOrganizationOrgId(clientId, orgId)
				.orElseThrow(() -> new ResourceNotFound("Client not found with id: " + clientId));
		return clientMapper.toResponseDTO(client);
	}

	@Override
	public ClientRegisterResponseDTO updateClient(Long clientId, ClientRegisterRequestDTO dto, Long orgId) {
		Client client = clientRepository.findByClientIdAndOrganizationOrgId(clientId, orgId)
				.orElseThrow(() -> new ResourceNotFound("Client not found with id: " + clientId));

		client.setClientName(dto.getClientName());
		client.setContactPerson(dto.getContactPerson());
		client.setEmail(dto.getEmail());
		client.setAddress(dto.getAddress());

		clientRepository.save(client);

		return clientMapper.toResponseDTO(client);
	}

	@Override
	public void deleteClient(Long clientId, Long orgId) {
		Client client = clientRepository.findByClientIdAndOrganizationOrgId(clientId, orgId)
				.orElseThrow(() -> new ResourceNotFound("Client not found with id: " + clientId));
		clientRepository.delete(client);
	}
}
