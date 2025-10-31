package com.aurionpro.service;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.aurionpro.dto.PayrollRunRequestDTO;
import com.aurionpro.dto.PayrollRunResponseDTO;
import com.aurionpro.entity.Employee;
import com.aurionpro.entity.Organization;
import com.aurionpro.entity.PayrollEntry;
import com.aurionpro.entity.PayrollEntryStatus;
import com.aurionpro.entity.PayrollRun;
import com.aurionpro.entity.PayrollRunStatus;
import com.aurionpro.entity.User;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.exception.UserApiException;
import com.aurionpro.mapper.PayrollEntryMapper;
import com.aurionpro.mapper.PayrollRunMapper;
import com.aurionpro.notification.EmailService.EmailService;
import com.aurionpro.repository.EmployeeRepository;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.repository.PayrollEntryRepository;
import com.aurionpro.repository.PayrollRunRepository;
import com.aurionpro.repository.UserRepository;

import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;

@Transactional
@Service
public class PayrollServiceImpl implements PayrollService{

	private final PayrollRunRepository payrollRunRepository;
    private final OrganizationRepository organizationRepository;
    private final EmployeeRepository employeeRepository;
    private final PayrollRunMapper payrollRunMapper;
    private final PayrollEntryMapper payrollEntryMapper;
    private final EmailService emailService;
    private final UserRepository userRepo;
    private final PayrollEntryRepository payrollEntryRepository;
    
    @Autowired
    public PayrollServiceImpl(PayrollRunRepository payrollRunRepository,
                                 OrganizationRepository organizationRepository,
                                 EmployeeRepository employeeRepository,
                                 PayrollRunMapper payrollRunMapper,
                                 PayrollEntryMapper payrollEntryMapper,EmailService emailService,UserRepository userRepo,PayrollEntryRepository payrollEntryRepository) {
        this.payrollRunRepository = payrollRunRepository;
        this.organizationRepository = organizationRepository;
        this.employeeRepository = employeeRepository;
        this.payrollRunMapper = payrollRunMapper;
        this.payrollEntryMapper = payrollEntryMapper;
        this.emailService=emailService;
        this.userRepo=userRepo;
        this.payrollEntryRepository=payrollEntryRepository;
    }

    @Override
    public PayrollRunResponseDTO createPayrollRun(PayrollRunRequestDTO dto,Organization org) {
    	
        int month = Integer.parseInt(dto.getBatchMonth().split("-")[1]);
        int year = Integer.parseInt(dto.getBatchMonth().split("-")[0]);
        
        for (Long empId : dto.getEmployeeIds()) {
            List<PayrollEntry> existingEntries = payrollEntryRepository.findByEmployeeEmpId(empId);
            boolean alreadyPaid = existingEntries.stream().anyMatch(entry -> 
                entry.getPayrollRun().getMonth() == month && entry.getPayrollRun().getYear() == year && (entry.getStatus()==PayrollEntryStatus.PENDING || entry.getStatus()==PayrollEntryStatus.APPROVED)
            );
            if (alreadyPaid) {
                Employee emp = employeeRepository.findById(empId).orElse(null);
                String empName = (emp != null) ? emp.getFirstName() : "ID " + empId;
                throw new UserApiException(HttpStatus.CONFLICT, 
                    "Employee " + empName + " is already included in a payroll batch for this month.");
            }
        }
    	
        
        PayrollRun payrollRun = payrollRunMapper.toEntityPayrollRun(dto);
        payrollRun.setOrganization(org);
        payrollRun.setCreatedAt(LocalDateTime.now());

        
        List<PayrollEntry> entries = dto.getEmployeeIds().stream()
        		.map(empId -> {
        		    Employee emp = employeeRepository.findByOrganizationOrgIdAndEmpId(org.getOrgId(), empId);
        		    if (emp == null) {
        		        throw new ResourceNotFound("Employee not found with ID: " + empId);
        		    }

        		    PayrollEntry entry = new PayrollEntry();
        		    double basic = emp.getOrgRole().getBasicSalary() != null ? emp.getOrgRole().getBasicSalary() : 0.0;
        		    double hra = emp.getOrgRole().getHra() != null ? emp.getOrgRole().getHra() : 0.0;
        		    double da = emp.getOrgRole().getDa() != null ? emp.getOrgRole().getDa() : 0.0;
        		    double pf = emp.getOrgRole().getPf() != null ? emp.getOrgRole().getPf() : 0.0;
        		    double other = emp.getOrgRole().getOtherAllowances() != null ? emp.getOrgRole().getOtherAllowances() : 0.0;

        		    entry.setBasicSalary(basic);
        		    entry.setHra(hra);
        		    entry.setDa(da);
        		    entry.setPf(pf);
        		    entry.setOtherAllowances(other);

        		    double fullMonthHours = 160;
        		    double monthlyFactor = entry.getWorkingHours() / fullMonthHours;
        		    double gross = (basic + hra + da + other) * monthlyFactor - pf;
        		    double net = gross - (entry.getDeductions() != null ? entry.getDeductions() : 0);
        		    entry.setGrossSalary(gross);
        		    entry.setNetSalary(net);

        		    entry.setEmployee(emp);
        		    entry.setPayrollRun(payrollRun);
        		    return entry;
        		})

        		 .collect(Collectors.toList());

        payrollRun.setEntries(entries);
        payrollRun.setTotalAmount(entries.stream().mapToDouble(PayrollEntry::getNetSalary).sum());
        payrollRun.setBatchName(dto.getBatchName());

        PayrollRun savedRun = payrollRunRepository.save(payrollRun);
        
        PayrollRunResponseDTO res=payrollRunMapper.toPayrollRunResponseDTO(savedRun);
        
        return res;
    }

    @Override
    public PayrollRunResponseDTO getPayrollRunById(Long payrollRunId, Principal principal) {
        PayrollRun run = payrollRunRepository.findById(payrollRunId)
                .orElseThrow(() -> new ResourceNotFound("Payroll Run not found with ID: " + payrollRunId));

       
        User user = userRepo.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFound("User not found"));

        boolean isBankAdmin = user.getRoles().stream()
                .anyMatch(role -> role.getRoleName().equals("ROLE_BANK_ADMIN"));
        boolean isOrgAdmin = user.getRoles().stream()
                .anyMatch(role -> role.getRoleName().equals("ROLE_ORG_ADMIN"));

        if (isOrgAdmin) {
          
            if (!run.getOrganization().getOrgId().equals(user.getOrganization().getOrgId())) {
                throw new AccessDeniedException("You are not authorized to access this payroll run.");
            }
        } 
      

        return payrollRunMapper.toPayrollRunResponseDTO(run);
    }


    @Override
    public List<PayrollRunResponseDTO> getAllPayrollRunsByOrganization(Long organizationId) {
        return payrollRunRepository.findByOrganizationOrgId(organizationId)
                .stream()
                .map(payrollRunMapper::toPayrollRunResponseDTO)
                .toList();
    }
    
    
    @Override
    public List<PayrollRunResponseDTO> getPendingPayrollsByOrganization(Long organizationId) {
        return payrollRunRepository.findByOrganizationOrgIdAndStatus(organizationId, PayrollRunStatus.INITIATED)
                .stream()
                .map(payrollRunMapper::toPayrollRunResponseDTO)
                .toList();
    }

    @Override
    public void approvePayrollRun(Long payrollRunId) {
        PayrollRun run = payrollRunRepository.findById(payrollRunId)
                .orElseThrow(() -> new ResourceNotFound("Payroll Run not found with ID: " + payrollRunId));

        run.setStatus(PayrollRunStatus.APPROVED);
        run.getEntries().forEach(entry -> entry.setStatus(PayrollEntryStatus.APPROVED));
        payrollRunRepository.save(run);

        for (PayrollEntry entry : run.getEntries()) {
            Employee emp = entry.getEmployee();
            Organization org = run.getOrganization();

            String subject = "Salary Credited - " + org.getOrgName();

            String body = String.format("""
                    <html>
                    <body style="font-family: Arial, sans-serif; color: #333;">
                        <div style="max-width: 600px; margin: auto; border: 1px solid #ddd; border-radius: 8px; padding: 20px;">
                            <h2 style="color: #2E86C1; text-align: center;">Salary Credited Notification</h2>
                            <p>Dear <strong>%s</strong>,</p>
                            <p>Your salary for the current payroll cycle has been successfully credited.</p>

                            <table style="width: 100%%; border-collapse: collapse; margin: 20px 0;">
                                <thead>
                                    <tr style="background-color: #f2f2f2; text-align: left;">
                                        <th style="padding: 8px; border: 1px solid #ddd;">Detail</th>
                                        <th style="padding: 8px; border: 1px solid #ddd;">Value</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr>
                                        <td style="padding: 8px; border: 1px solid #ddd;">Organization</td>
                                        <td style="padding: 8px; border: 1px solid #ddd;">%s</td>
                                    </tr>
                                    <tr>
                                        <td style="padding: 8px; border: 1px solid #ddd;">Gross Salary</td>
                                        <td style="padding: 8px; border: 1px solid #ddd;">%.2f</td>
                                    </tr>
                                    <tr>
                                        <td style="padding: 8px; border: 1px solid #ddd;">Deductions</td>
                                        <td style="padding: 8px; border: 1px solid #ddd;">%.2f</td>
                                    </tr>
                                    <tr>
                                        <td style="padding: 8px; border: 1px solid #ddd;">Net Salary Credited</td>
                                        <td style="padding: 8px; border: 1px solid #ddd; color: green; font-weight: bold;">%.2f</td>
                                    </tr>
                                    <tr>
                                        <td style="padding: 8px; border: 1px solid #ddd;">Status</td>
                                        <td style="padding: 8px; border: 1px solid #ddd;">%s</td>
                                    </tr>
                                </tbody>
                            </table>

                            <p>Thank you for your hard work and dedication!</p>
                            <p>Regards,<br><strong>%s Payroll Team</strong></p>
                        </div>
                    </body>
                    </html>
                    """,
                    emp.getFirstName() + " " + emp.getLastName(),
                    org.getOrgName(),
                    entry.getGrossSalary(),
                    entry.getDeductions() != null ? entry.getDeductions() : 0.0,
                    entry.getNetSalary(),
                    entry.getStatus().name(),
                    org.getOrgName()
            );

            try {
                emailService.sendHtmlEmail(emp.getEmail(), subject, body);
            } catch (MessagingException e) {
                System.err.println("Failed to send salary credited email to " + emp.getEmail() + ": " + e.getMessage());
            }
        }
    }



    
    @Override
    public void rejectPayrollRun(Long payrollRunId, String reason) {
        PayrollRun run = payrollRunRepository.findById(payrollRunId)
                .orElseThrow(() -> new ResourceNotFound("Payroll Run not found with ID: " + payrollRunId));

        
        run.setStatus(PayrollRunStatus.REJECTED);
        run.setRejectionReason(reason); 

      
        run.getEntries().forEach(entry -> entry.setStatus(PayrollEntryStatus.REJECTED));
        
        payrollRunRepository.save(run);

        
        Organization org = run.getOrganization();
        if (org != null && org.getEmail() != null) {
            String subject = "Action Required: Payroll Batch '" + run.getBatchName() + "' Rejected";
            String content = String.format("""
                    <p>Dear %s Admin,</p>
                    <p>The payroll batch "<strong>%s</strong>" for the period %s has been <strong>rejected</strong> by the bank.</p>
                    <p><strong>Reason for Rejection:</strong></p>
                    <p style="padding: 10px; border-left: 3px solid #dc3545; background-color: #f8d7da; font-style: italic;">
                        %s
                    </p>
                    <p>Please review the reason, make the necessary corrections, and create a new payroll run.</p>
                    """, org.getOrgName(), run.getBatchName(), run.getMonth() + "/" + run.getYear(), reason);
            try {
                emailService.sendHtmlEmail(org.getEmail(), subject, content);
            } catch (Exception e) {
                System.err.println("Failed to send payroll rejection email to: " + org.getEmail());
            }
        }
    }


}
