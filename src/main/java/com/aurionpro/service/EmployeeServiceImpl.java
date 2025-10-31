package com.aurionpro.service;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.aurionpro.dto.BulkEmployeeUploadResponseDTO;
import com.aurionpro.dto.EmployeeBankApprovalDTO;
import com.aurionpro.dto.EmployeeKycUploadRequestDTO;
import com.aurionpro.dto.EmployeeKycUploadResponseDTO;
import com.aurionpro.entity.Department;
import com.aurionpro.entity.Employee;
import com.aurionpro.entity.KycStatus;
import com.aurionpro.entity.OrgRole;
import com.aurionpro.entity.Organization;
import com.aurionpro.entity.Role;
import com.aurionpro.entity.User;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.mapper.EmployeeMapper;
import com.aurionpro.notification.EmailService.EmailService;
import com.aurionpro.repository.DepartmentRepository;
import com.aurionpro.repository.EmployeeRepository;
import com.aurionpro.repository.OrgRoleRepository;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.repository.RoleRepository;
import com.aurionpro.repository.UserRepository;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository empRepo;
    private final OrganizationRepository orgRepo;
    private final DepartmentRepository deptRepo;
    private final OrgRoleRepository orgRoleRepo;
    private final EmployeeMapper empMapper;
    private final Cloudinary cloudinary;
    private final RoleRepository roleRepo;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepo;
    private final EmailService emailService;
    private String password;

    
    @Override
    public EmployeeKycUploadResponseDTO createEmployee(EmployeeKycUploadRequestDTO dto, MultipartFile kycFile,Organization org) {

       
        Department dept = deptRepo.findById(dto.getDeptId())
                .orElseThrow(() -> new ResourceNotFound("Department not found"));
        OrgRole role = orgRoleRepo.findById(dto.getOrgRoleId())
                .orElseThrow(() -> new ResourceNotFound("OrgRole not found"));

        Employee emp = empMapper.toEntityEmployee(dto);
        emp.setOrganization(org);
        emp.setDepartment(dept);
        emp.setOrgRole(role);

        emp.setKycApproved(false);
        emp.setCanLogin(false);

        if (kycFile != null && !kycFile.isEmpty()) {
            try {
                var uploadResult = cloudinary.uploader().upload(kycFile.getBytes(), ObjectUtils.asMap(
                        "folder", "employee_kyc",
                        "public_id", "emp_" + emp.getEmail() + "_kyc",
                        "resource_type", "raw"
                        
                        
                ));

                String documentUrl = uploadResult.get("secure_url").toString();
                emp.setKycDocumentUrl(documentUrl);
                emp.setKycStatus(KycStatus.UPLOADED);

            } catch (IOException e) {
                throw new RuntimeException("Failed to upload employee KYC document", e);
            }
        }

        Role employeeRole = roleRepo.findByRoleName("ROLE_EMPLOYEE")
                .orElseThrow(() -> new ResourceNotFound("EMPLOYEE role not found"));

        User user = new User();
        user.setUsername(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        password=dto.getPassword();
        user.setEnabled(false); 
        user.getRoles().add(employeeRole);
        user.setEmployee(emp);

        User savedUser = userRepo.save(user);
        emp.setUser(savedUser);
        Employee savedEmp = empRepo.save(emp);

       
        String subject = "Welcome to " + org.getOrgName() + " - KYC Pending";
        String content = "<p>Dear " + emp.getFirstName() + " " + emp.getLastName() + ",</p>"
                + "<p>Your employee account has been created successfully.</p>"
                + "<p><b>Username:</b> " + dto.getEmail() + "<br>"
                + "<b>Temporary Password:</b> " + dto.getPassword() + "</p>"
                + "<p>Your KYC document is currently pending approval. You will be able to log in once your KYC is approved by the bank.</p>"
                + "<p>Thank you for joining " + org.getOrgName() + ".</p>";

        try {
			emailService.sendHtmlEmail(dto.getEmail(), subject, content);
		} catch (MessagingException e) {
			
			e.printStackTrace();
		}

        EmployeeKycUploadResponseDTO res = empMapper.toKycUploadResponse(savedEmp);
        res.setPassword(dto.getPassword());
        return res;
    }

    
    @Override
    public BulkEmployeeUploadResponseDTO bulkCreateEmployees(MultipartFile csvFile, MultipartFile zipFile, Organization org) {
        int successCount = 0;
        int failureCount = 0;
        List<String> errors = new ArrayList<>();

        try {
            // Step 1: Unzip all KYC documents into memory
            Map<String, byte[]> kycDocs = unzipToMap(zipFile);

            // Step 2: Parse the CSV file
            BufferedReader fileReader = new BufferedReader(new InputStreamReader(csvFile.getInputStream(), StandardCharsets.UTF_8));
            CSVParser csvParser = new CSVParser(fileReader, CSVFormat.DEFAULT.withFirstRecordAsHeader().withIgnoreHeaderCase().withTrim());

            for (CSVRecord csvRecord : csvParser) {
                try {
                    String email = csvRecord.get("email");
                    if (userRepo.existsByusername(email)) {
                        throw new Exception("Email already exists");
                    }

                    String kycDocName = csvRecord.get("kycDocName");
                    if (!kycDocs.containsKey(kycDocName)) {
                        throw new Exception("KYC document not found in ZIP");
                    }

                    byte[] kycFileBytes = kycDocs.get(kycDocName);

                    // Step 3: Upload KYC to Cloudinary
                    var uploadResult = cloudinary.uploader().upload(kycFileBytes, ObjectUtils.asMap(
                        "folder", "employee_kyc",
                        "public_id", "emp_" + email + "_kyc",
                        "resource_type", "raw"
                    ));
                    String documentUrl = uploadResult.get("secure_url").toString();

                    // Step 4: Create employee and send mail
                    createSingleEmployeeFromRecord(csvRecord, org, documentUrl);

                    successCount++;
                } catch (Exception e) {
                    failureCount++;
                    errors.add("Row " + csvRecord.getRecordNumber() + " (Email: " + csvRecord.get("email") + "): " + e.getMessage());
                }
            }

        } catch (IOException e) {
            failureCount = -1; // Indicates total failure
            errors.add("Failed to process files: " + e.getMessage());
        }

        return new BulkEmployeeUploadResponseDTO(successCount, failureCount, errors);
    }

    private void createSingleEmployeeFromRecord(CSVRecord record, Organization org, String kycUrl) {
        Department dept = deptRepo.findById(Long.parseLong(record.get("deptId")))
                .orElseThrow(() -> new ResourceNotFound("Department not found with ID: " + record.get("deptId")));
        OrgRole role = orgRoleRepo.findById(Long.parseLong(record.get("orgRoleId")))
                .orElseThrow(() -> new ResourceNotFound("OrgRole not found with ID: " + record.get("orgRoleId")));

        Employee emp = new Employee();
        String[] nameParts = record.get("name").split(" ", 2);
        emp.setFirstName(nameParts[0]);
        emp.setLastName(nameParts.length > 1 ? nameParts[1] : "");
        emp.setEmail(record.get("email"));
        emp.setPhoneNumber(record.get("phone"));
        emp.setDateOfJoining(java.time.LocalDate.parse(record.get("joiningDate")));

        emp.setOrganization(org);
        emp.setDepartment(dept);
        emp.setOrgRole(role);

        emp.setKycDocumentUrl(kycUrl);
        emp.setKycStatus(KycStatus.UPLOADED);
        emp.setKycApproved(false);
        emp.setCanLogin(false);

        Role employeeRole = roleRepo.findByRoleName("ROLE_EMPLOYEE")
                .orElseThrow(() -> new ResourceNotFound("EMPLOYEE role not found"));

        User user = new User();
        user.setUsername(record.get("email"));
        user.setPassword(passwordEncoder.encode(record.get("password")));
        user.setEnabled(false);
        user.getRoles().add(employeeRole);
        user.setEmployee(emp);

        userRepo.save(user);
        emp.setUser(user);
        empRepo.save(emp);

       
        String subject = "Welcome to " + org.getOrgName() + " - KYC Pending";
        String content = "<p>Dear " + record.get("name") + ",</p>"
                + "<p>Your employee account has been created successfully via a bulk upload.</p>"
                + "<p><b>Username:</b> " + record.get("email") + "<br>"
                + "<b>Temporary Password:</b> " + record.get("password") + "</p>"
                + "<p>Your KYC document is currently pending approval. You will be able to log in once your KYC is approved by the bank.</p>"
                + "<p>Thank you for joining " + org.getOrgName() + ".</p>";

        try {
            emailService.sendHtmlEmail(record.get("email"), subject, content);
        } catch (Exception e) {
            System.err.println("CRITICAL: Failed to send welcome email to " + record.get("email") + " during bulk upload. Error: " + e.getMessage());
        }
        
    }

    private Map<String, byte[]> unzipToMap(MultipartFile zipFile) throws IOException {
        Map<String, byte[]> files = new HashMap<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipFile.getBytes()))) {
            ZipEntry zipEntry;
            while ((zipEntry = zis.getNextEntry()) != null) {
                if (!zipEntry.isDirectory()) {
                    files.put(zipEntry.getName(), zis.readAllBytes());
                }
            }
        }
        return files;
    }

    

    @Override
    public List<EmployeeKycUploadResponseDTO> getPendingKycRequests(Long orgId) {
        List<Employee> pending = empRepo.findByOrganizationOrgIdAndKycApprovedFalse(orgId);
        return pending.stream().map(empMapper::toKycUploadResponse).collect(Collectors.toList());
    }

    @Override
    public List<EmployeeKycUploadResponseDTO> getAllKycRequests(Long orgId) {
        List<Employee> all = empRepo.findByOrganizationOrgId(orgId);
        return all.stream().map(empMapper::toKycUploadResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeBankApprovalDTO approveEmployeeKyc(Long employeeId) {
        Employee emp = empRepo.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"));

       
        String bankCode = "HDFC";
        String branchCode = String.format("%04d", (int) (Math.random() * 10000));
        String accountNumber = generateAccountNumber();
        String ifsc = bankCode + "000" + branchCode;

        
        emp.setKycApproved(true);
        emp.setCanLogin(true);
        emp.setKycStatus(KycStatus.APPROVED);
        emp.setBankAccountNumber(accountNumber);
        emp.setIfsc(ifsc);
        empRepo.save(emp);

        if (emp.getUser() != null) {
            User user = emp.getUser();
            user.setEnabled(true);
            userRepo.save(user);
        }

        
        String subject = "KYC Approved - Account Ready to Login";
        String content = "<p>Dear " + emp.getFirstName() + " " + emp.getLastName() + ",</p>"
                + "<p>Your KYC document has been approved successfully.</p>"
                + "<p>You can now log in to your employee account with the following credentials:</p>"
                + "<p><b>Username:</b> " + emp.getUser().getUsername() + "<br>"
                + "<b>Password:</b> "+password+"</p>"
                + "<p>Your bank account has also been created:</p>"
                + "<p><b>Account Number:</b> " + accountNumber + "<br>"
                + "<b>IFSC:</b> " + ifsc + "</p>"
                + "<p>Welcome aboard!</p>";

        try {
			emailService.sendHtmlEmail(emp.getEmail(), subject, content);
		} catch (MessagingException e) {
			
			e.printStackTrace();
		}

        EmployeeBankApprovalDTO res = empMapper.toEmployeeBankApprovalDTO(emp);
        res.setEmployeeName(emp.getFirstName() + " " + emp.getLastName());

        return res;
    }

    
    private String generateAccountNumber() {
        long min = 1000000000L; 
        long max = 9999999999L;
        return String.valueOf(min + (long) (Math.random() * (max - min)));
    }


    @Override
    public EmployeeKycUploadResponseDTO rejectEmployeeKyc(Long employeeId,String reason) {
        Employee emp = empRepo.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"));

        emp.setKycApproved(false);
        emp.setCanLogin(false);
        emp.setKycStatus(KycStatus.REJECTED);
        emp.setRejectionReason(reason);
        empRepo.save(emp);

        String subject = "Action Required: Your KYC Submission has been Rejected";
        String content = String.format("""
                <p>Dear %s %s,</p>
                <p>We regret to inform you that your submitted KYC document has been <strong>rejected</strong> by the bank.</p>
                <p><strong>Reason for Rejection:</strong></p>
                <p style="padding: 10px; border-left: 3px solid #dc3545; background-color: #f8d7da; font-style: italic;">
                    %s
                </p>
                <p>Please contact your organization's administrator to resolve this issue and re-submit the correct documents.</p>
                <p>You will not be able to log in until your KYC is approved.</p>
                <p>Thank you.</p>
                """, emp.getFirstName(), emp.getLastName(), reason); 

        try {
			emailService.sendHtmlEmail(emp.getEmail(), subject, content);
		} catch (Exception e) {
			e.printStackTrace();
            System.err.println("Failed to send KYC rejection email to employee: " + emp.getEmail());
		}

        return empMapper.toKycUploadResponse(emp);
    }


	@Override
	public List<EmployeeKycUploadResponseDTO> getEmployeesByOrganization(Long orgId) {
		List<Employee> employees = empRepo.findByOrganizationOrgId(orgId);

        return employees.stream()
                .map(empMapper::toKycUploadResponse)
                .toList();
		
	}


	@Override
	public EmployeeKycUploadResponseDTO getEmployeeById(Long empId, Principal principal) {

	   
	    User user = userRepo.findByUsername(principal.getName())
	            .orElseThrow(() -> new ResourceNotFound("User not found with email: " + principal.getName()));

	    
	    Set<String> roleNames = user.getRoles().stream()
	            .map(Role::getRoleName)
	            .collect(Collectors.toSet());

	    Employee emp;

	    if (roleNames.contains("ROLE_BANK_ADMIN")) {
	     
	        emp = empRepo.findById(empId)
	                .orElseThrow(() -> new ResourceNotFound("Employee not found with id " + empId));
	    } 
	    else if (roleNames.contains("ROLE_ORG_ADMIN")) {
	       
	        Long orgId = user.getOrganization().getOrgId();
	        emp = empRepo.findByOrganizationOrgIdAndEmpId(orgId, empId);

	        if (emp == null) {
	            throw new ResourceNotFound("Employee not found in your organization with id " + empId);
	        }
	    } 
	    else {
	        throw new AccessDeniedException("You are not authorized to access this resource.");
	    }

	    return empMapper.toKycUploadResponse(emp);
	}
	
	
//	
//	@Override
//	public EmployeeKycUploadResponseDTO updateEmployee(Long empId, EmployeeKycUploadRequestDTO dto, MultipartFile kycFile, Organization org) {
//	    Employee emp = empRepo.findById(empId)
//	            .orElseThrow(() -> new ResourceNotFound("Employee not found"));
//
//	  
//	    if (!emp.getOrganization().getOrgId().equals(org.getOrgId())) {
//	        throw new AccessDeniedException("You are not authorized to update this employee.");
//	    }
//
//	    
//	    if (dto.getName() != null && !dto.getName().trim().isEmpty()) {
//	        String[] parts = dto.getName().trim().split(" ", 2);
//	        emp.setFirstName(parts[0]);
//	        emp.setLastName(parts.length > 1 ? parts[1] : "");
//	    }
//
//	    if (dto.getEmail() != null) emp.setEmail(dto.getEmail());
//	    if (dto.getPhone() != null) emp.setPhoneNumber(dto.getPhone());
//	    if (dto.getJoiningDate() != null) emp.setDateOfJoining(java.time.LocalDate.parse(dto.getJoiningDate()));
//
//	    
//	    if (dto.getDeptId() != null) {
//	        Department dept = deptRepo.findById(dto.getDeptId())
//	                .orElseThrow(() -> new ResourceNotFound("Department not found"));
//	        emp.setDepartment(dept);
//	    }
//
//	   
//	    if (dto.getOrgRoleId() != null) {
//	        OrgRole role = orgRoleRepo.findById(dto.getOrgRoleId())
//	                .orElseThrow(() -> new ResourceNotFound("OrgRole not found"));
//	        emp.setOrgRole(role);
//	    }
//
//	    
//	    if (kycFile != null && !kycFile.isEmpty()) {
//	        try {
//	            var uploadResult = cloudinary.uploader().upload(kycFile.getBytes(), ObjectUtils.asMap(
//	                    "folder", "employee_kyc",
//	                    "public_id", "emp_" + emp.getEmail() + "_kyc_updated",
//	                    "resource_type", "raw"
//	            ));
//	            String documentUrl = uploadResult.get("secure_url").toString();
//	            emp.setKycDocumentUrl(documentUrl);
//	            emp.setKycStatus(KycStatus.UPLOADED);
//	            emp.setKycApproved(false);
//	            emp.setCanLogin(false);
//	        } catch (IOException e) {
//	            throw new RuntimeException("Failed to upload updated KYC document", e);
//	        }
//	    }
//
//	    Employee updatedEmp = empRepo.save(emp);
//	    return empMapper.toKycUploadResponse(updatedEmp);
//	}
//

	 @Override
	    public void deleteEmployee(Long empId, Principal principal) {
	       
	        String adminEmail = principal.getName();
	        Organization adminOrg = orgRepo.findByEmail(adminEmail)
	                .orElseThrow(() -> new ResourceNotFound("Organization not found for the logged-in admin."));

	       
	        Employee empToDelete = empRepo.findById(empId)
	                .orElseThrow(() -> new ResourceNotFound("Employee not found with ID: " + empId));

	        
	        if (!empToDelete.getOrganization().getOrgId().equals(adminOrg.getOrgId())) {
	            throw new AccessDeniedException("Authorization Error: You can only delete employees from your own organization.");
	        }

	        if (empToDelete.getUser() != null) {
	            userRepo.delete(empToDelete.getUser());
	        }
	       
	        empRepo.delete(empToDelete);
	    }




}
