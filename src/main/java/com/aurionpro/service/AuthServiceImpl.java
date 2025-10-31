package com.aurionpro.service;


import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aurionpro.dto.AuthRequestDTO;
import com.aurionpro.dto.AuthResponseDTO;
import com.aurionpro.dto.OrgRegisterRequestDTO;
import com.aurionpro.dto.OrgRegisterResponseDTO;
import com.aurionpro.entity.Client;
import com.aurionpro.entity.Employee;
import com.aurionpro.entity.KycStatus;
import com.aurionpro.entity.Organization;
import com.aurionpro.entity.Role;
import com.aurionpro.entity.User;
import com.aurionpro.entity.Vendor;
import com.aurionpro.exception.UserApiException;
import com.aurionpro.mapper.OrganizationMapper;
import com.aurionpro.notification.EmailService.EmailService;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.repository.RoleRepository;
import com.aurionpro.repository.UserRepository;
import com.aurionpro.security.JwtTokenProvider;



@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    @Autowired
    private OrganizationRepository orgRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private RoleRepository roleRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private EmailService emailService;

    @Autowired
    private OrganizationMapper orgMapper;

    @Override
    public OrgRegisterResponseDTO registerOrganization(OrgRegisterRequestDTO registerRequestDTO) {
        if (orgRepo.existsByEmail(registerRequestDTO.getEmail())) {
            throw new UserApiException(HttpStatus.BAD_REQUEST, "Organization with this email already exists");
        }

        Organization org = new Organization();
        org.setOrgName(registerRequestDTO.getName());
        org.setEmail(registerRequestDTO.getEmail());
        org.setVerified(false);
        org.setApprovedByBank(false);
        org.setKycDocumentUrl(null);
        org.setKycStatus(KycStatus.NOT_UPLOADED);

        orgRepo.save(org);

        User orgAdmin = new User();
        orgAdmin.setUsername(registerRequestDTO.getEmail());
        orgAdmin.setPassword(passwordEncoder.encode(registerRequestDTO.getPassword()));
        orgAdmin.setOrganization(org);
        orgAdmin.setEnabled(true);

        Role orgAdminRole = roleRepo.findByRoleName("ROLE_ORG_ADMIN")
                .orElseThrow(() -> new UserApiException(HttpStatus.NOT_FOUND, "Org Admin role not found"));
        orgAdmin.getRoles().add(orgAdminRole);
        org.getUsers().add(orgAdmin);
        userRepo.save(orgAdmin);

        try {
            emailService.sendVerificationEmail(org.getEmail(), org.getOrgName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        OrgRegisterResponseDTO responseDTO = orgMapper.toOrgRegisterResponseDTO(org);
        responseDTO.setStatus("PENDING_VERIFICATION");
        responseDTO.setMesssage("Organization registered successfully. Verification email sent to OrgAdmin.");

        return responseDTO;
    }

    @Override
    public AuthResponseDTO login(AuthRequestDTO authRequestDTO) {
        User user = userRepo.findByUsername(authRequestDTO.getEmail())
                .orElseThrow(() -> new UserApiException(HttpStatus.NOT_FOUND, "User not found"));

       //Employee Login
        if (user.getEmployee() != null) {
            Employee emp = user.getEmployee();

            if (!emp.isKycApproved() || emp.getKycStatus() != KycStatus.APPROVED) {
                throw new UserApiException(HttpStatus.UNAUTHORIZED,
                    "Your KYC is pending bank approval. You cannot login yet.");
            }

           
            try {
                Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        authRequestDTO.getEmail(),
                        authRequestDTO.getPassword()
                    )
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
                String token = tokenProvider.generateToken(authentication);

                AuthResponseDTO response = new AuthResponseDTO();
                response.setToken(token);
                response.setOrgId(emp.getOrganization().getOrgId().toString());
                response.setRoles(Arrays.asList("ROLE_EMPLOYEE"));
                response.setOrgName(emp.getOrganization().getOrgName());
                return response;

            } catch (BadCredentialsException e) {
                throw new UserApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
            }
        }
        
        
        
        //Client Login
        
        if (user.getClient() != null) {
            Client client = user.getClient();

           
            try {
                Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        authRequestDTO.getEmail(),
                        authRequestDTO.getPassword()
                    )
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
                String token = tokenProvider.generateToken(authentication);

                AuthResponseDTO response = new AuthResponseDTO();
                response.setToken(token);
                response.setOrgId(client.getOrganization().getOrgId().toString());
                response.setRoles(Arrays.asList("ROLE_CLIENT"));
                response.setOrgName(client.getOrganization().getOrgName());
                return response;

            } catch (BadCredentialsException e) {
                throw new UserApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
            }
        }

        
  //Vendor Login
        
        if (user.getVendor() != null) {
            Vendor vendor = user.getVendor();

           
            try {
                Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        authRequestDTO.getEmail(),
                        authRequestDTO.getPassword()
                    )
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
                String token = tokenProvider.generateToken(authentication);

                AuthResponseDTO response = new AuthResponseDTO();
                response.setToken(token);
                response.setOrgId(vendor.getOrganization().getOrgId().toString());
                response.setRoles(Arrays.asList("ROLE_VENDOR"));
                response.setOrgName(vendor.getOrganization().getOrgName());
                return response;

            } catch (BadCredentialsException e) {
                throw new UserApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
            }
        }


        //Bank Login
        if (user.getOrganization() == null && user.getRoles().stream()
                .anyMatch(role -> role.getRoleName().equalsIgnoreCase("ROLE_BANK_ADMIN"))) {
            try {
                Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        authRequestDTO.getEmail(),
                        authRequestDTO.getPassword()
                    )
                );

                SecurityContextHolder.getContext().setAuthentication(authentication);
                String token = tokenProvider.generateToken(authentication);

                AuthResponseDTO response = new AuthResponseDTO();
                response.setToken(token);
                response.setOrgId("SBI");
                response.setRoles(Arrays.asList("ROLE_BANK_ADMIN"));;
                response.setOrgName("HDFC Bank");
                return response;

            } catch (BadCredentialsException e) {
                throw new UserApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
            }
        }

        //Organization Admin
        Organization org = user.getOrganization();
        if (org == null) {
            throw new UserApiException(HttpStatus.BAD_REQUEST, "User not associated with any organization.");
        }

        if (!org.isVerified()) {
            throw new UserApiException(HttpStatus.BAD_REQUEST, "Email verification pending. Please verify your email first.");
        }

        if (org.getKycStatus() == KycStatus.NOT_UPLOADED) {
            throw new UserApiException(HttpStatus.BAD_REQUEST, "Please upload KYC document before login.");
        }

        if ((org.getKycStatus() == KycStatus.PENDING_APPROVAL || org.getKycStatus() == KycStatus.REJECTED || org.getKycStatus() == KycStatus.UPLOADED)
                && !org.isApprovedByBank()) {
            throw new UserApiException(HttpStatus.BAD_REQUEST, "KYC verification pending or rejected. Please wait for bank approval.");
        }

        
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    authRequestDTO.getEmail(),
                    authRequestDTO.getPassword()
                )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String token = tokenProvider.generateToken(authentication);

            AuthResponseDTO response = new AuthResponseDTO();
            response.setToken(token);
            response.setRoles(Arrays.asList("ROLE_ORG_ADMIN"));
            response.setOrgId(org.getOrgId().toString());
            response.setOrgName(org.getOrgName());
            return response;

        } catch (BadCredentialsException e) {
            throw new UserApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
    }

     
    @Override
    public String verifyOrganizationEmail(String token) {
        String email = emailService.verifyToken(token);

        Organization org = orgRepo.findByEmail(email)
                .orElseThrow(() -> new UserApiException(HttpStatus.NOT_FOUND, "Organization not found"));

        org.setVerified(true);
        orgRepo.save(org);
        
        
        try {
            
            String subject = "Organization Email Verified Successfully";
            String body = "<p>Dear " + org.getOrgName() + ",</p>"
                    + "<p>Your email <b>" + org.getEmail() + "</b> has been successfully verified.</p>"
                    + "<p>Please complete your <b>KYC verification</b> to activate your organization profile.</p>"
                    + "<p>Log in to your account to upload KYC documents.</p>"
                    + "<br><p>Thank you,<br><b>Team AurionPro Payroll and payment Management System </b></p>";

            emailService.sendHtmlEmail(org.getEmail(), subject, body);
        } catch (Exception e) {
            e.printStackTrace();
            
            System.out.println("KYC reminder email failed to send: " + e.getMessage());
        }

        return "Organization email verified successfully. Please upload your KYC document.";
    }
}
