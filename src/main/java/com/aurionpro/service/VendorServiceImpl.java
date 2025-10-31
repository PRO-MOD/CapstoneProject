package com.aurionpro.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aurionpro.dto.ClientRegisterResponseDTO;
import com.aurionpro.dto.VendorRegisterRequestDTO;
import com.aurionpro.dto.VendorRegisterResponseDTO;
import com.aurionpro.entity.Client;
import com.aurionpro.entity.Organization;
import com.aurionpro.entity.Role;
import com.aurionpro.entity.User;
import com.aurionpro.entity.Vendor;
import com.aurionpro.entity.VendorPayment;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.mapper.VendorMapper;
import com.aurionpro.notification.EmailService.EmailService;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.repository.RoleRepository;
import com.aurionpro.repository.UserRepository;
import com.aurionpro.repository.VendorRepository;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class VendorServiceImpl implements VendorService {

	private final VendorRepository vendorRepo;
	private final OrganizationRepository orgRepo;
	private final VendorMapper mapper;
	private final RoleRepository roleRepo;
	private final PasswordEncoder passwordEncoder;
	private final UserRepository userRepo;
	private final EmailService emailService;
	

	@Override
	public VendorRegisterResponseDTO registerVendor(VendorRegisterRequestDTO dto, Long orgId) {
		Organization org = orgRepo.findById(orgId).orElseThrow(() -> new ResourceNotFound("Organization not found"));
		Vendor vendor = mapper.toEntity(dto);
		vendor.setOrganization(org);

		Vendor savedVendor = vendorRepo.save(vendor);

		Role vendorRole = roleRepo.findByRoleName("ROLE_VENDOR")
				.orElseThrow(() -> new ResourceNotFound("Vendor role not found"));

		User user = new User();
		user.setUsername(dto.getEmail());
		user.setPassword(passwordEncoder.encode(dto.getPassword()));
		user.setEnabled(true);
		user.getRoles().add(vendorRole);
		user.setVendor(savedVendor);

		User savedUser = userRepo.save(user);

		savedVendor.setUser(savedUser);
		Vendor updatedVendor = vendorRepo.save(savedVendor);

		vendor.setCanLogin(true);
		
		VendorRegisterResponseDTO res=mapper.toDTO(updatedVendor);;
		res.setPassword(dto.getPassword());
		
		
		try {
			String subject = "Welcome to " + org.getOrgName() + " Portal!";
			String body = "<p>Dear " + dto.getVendorName() + ",</p>"
					+ "<p>Your vendor account has been successfully registered under <b>"
					+ org.getOrgName() + "</b>.</p>"
					+ "<p><b>Login Credentials:</b></p>"
					+ "<ul>"
					+ "<li><b>Username:</b> " + dto.getEmail() + "</li>"
					+ "<li><b>Password:</b> " + dto.getPassword() + "</li>"
					+ "</ul>"
					+ "<p>You can now log in to the portal and manage your transactions.</p>"
					+ "<br>"
					+ "<p>Regards,<br>" + org.getOrgName() + " Team</p>";

			emailService.sendHtmlEmail(dto.getEmail(), subject, body);
			System.out.println("Vendor registration email sent to: " + dto.getEmail());
		} catch (MessagingException e) {
			System.err.println("Failed to send vendor registration email: " + e.getMessage());
		}

		
		
		return res;

	}

	@Override
	public List<VendorRegisterResponseDTO> getAllVendors(Long orgId) {
		return vendorRepo.findByOrganizationOrgId(orgId).stream().map(mapper::toDTO).collect(Collectors.toList());
	}

	@Override
	public VendorRegisterResponseDTO getVendorById(Long vendorId) {
		Vendor vendor = vendorRepo.findById(vendorId).orElseThrow(() -> new ResourceNotFound("Vendor not found"));
		return mapper.toDTO(vendor);
	}

	@Override
	public VendorRegisterResponseDTO updateVendor(Long vendorId, VendorRegisterRequestDTO dto) {
		Vendor vendor = vendorRepo.findById(vendorId).orElseThrow(() -> new ResourceNotFound("Vendor not found"));
		mapper.updateEntityFromDTO(dto, vendor);
		return mapper.toDTO(vendorRepo.save(vendor));
	}

	@Override
	public void deleteVendor(Long vendorId) {
		Vendor vendor = vendorRepo.findById(vendorId).orElseThrow(() -> new ResourceNotFound("Vendor not found"));
		vendorRepo.delete(vendor);
	}
	
	
	
	

   
}