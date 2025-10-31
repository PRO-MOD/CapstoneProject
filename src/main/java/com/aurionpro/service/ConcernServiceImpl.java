package com.aurionpro.service;

import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aurionpro.dto.ConcernDetailResponseDTO;
import com.aurionpro.dto.RaiseConcernRequestDTO;
import com.aurionpro.dto.RaiseConcernResponseDTO;
import com.aurionpro.entity.Concern;
import com.aurionpro.entity.ConcernStatus;
import com.aurionpro.entity.Employee;
import com.aurionpro.entity.PayrollEntry;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.mapper.ConcernMapper;
import com.aurionpro.notification.EmailService.EmailService;
import com.aurionpro.repository.ConcernRepository;
import com.aurionpro.repository.EmployeeRepository;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.repository.PayrollEntryRepository;

import jakarta.mail.MessagingException;

@Service
@Transactional
public class ConcernServiceImpl implements ConcernService {

    private final ConcernRepository concernRepository;
    private final ConcernMapper concernMapper;
    private final EmployeeRepository employeeRepository;
    private final OrganizationRepository organizationRepository;
    private final PayrollEntryRepository payrollEntryRepository;
    private final ModelMapper modelMapper;
    private final EmailService emailservice;

    public ConcernServiceImpl(
            ConcernRepository concernRepository,
            ConcernMapper concernMapper,
            EmployeeRepository employeeRepository,
            OrganizationRepository organizationRepository,
            PayrollEntryRepository payrollEntryRepository,
            ModelMapper modelMapper,EmailService emailservice) {
        this.concernRepository = concernRepository;
        this.concernMapper = concernMapper;
        this.employeeRepository = employeeRepository;
        this.organizationRepository = organizationRepository;
        this.payrollEntryRepository = payrollEntryRepository;
        this.modelMapper = modelMapper;
        this.emailservice=emailservice;
    }

    @Override
    public RaiseConcernResponseDTO raiseConcern(RaiseConcernRequestDTO dto, Long empId) {

        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"));

        PayrollEntry payrollEntry = payrollEntryRepository.findByEmployeeEmpId(empId).stream()
                .filter(e -> e.getPayrollRun() != null
                        && e.getPayrollRun().getYear() == dto.getYear()
                        && e.getPayrollRun().getMonth() == dto.getMonth())
                .findFirst()
                .orElseThrow(() -> new ResourceNotFound(
                        String.format("No payroll entry found for %d-%02d", dto.getYear(), dto.getMonth())));

        Concern concern = new Concern();
        concern.setRaisedByEmployee(employee);
        concern.setOrganization(employee.getOrganization());
        concern.setStatus(ConcernStatus.RAISED);
        concern.setSubject("Payroll Concern for Entry ID: " + payrollEntry.getPayrollEntryId());
        concern.setDescription(dto.getMessage());

        Concern savedConcern = concernRepository.save(concern);

        return new RaiseConcernResponseDTO(
                savedConcern.getConcernId(),
                savedConcern.getStatus().name(),
                "Concern raised successfully for payroll of " + dto.getMonth() + "/" + dto.getYear(),
                null);
    }

    
    @Override
    public RaiseConcernResponseDTO updateConcernStatus(Long concernId, ConcernStatus status, String reason) {
        Concern concern = concernRepository.findById(concernId)
                .orElseThrow(() -> new ResourceNotFound("Concern not found"));

        if (status == ConcernStatus.RAISED) {
            throw new IllegalArgumentException("Cannot revert a concern to RAISED status.");
        }

        concern.setStatus(status);
        concern.setResolutionDetails(reason);
        concern.setResolvedAt(LocalDateTime.now());

        Concern updatedConcern = concernRepository.save(concern);

        // Send notification email to the employee
        Employee employee = updatedConcern.getRaisedByEmployee();
        if (employee != null && employee.getEmail() != null) {
            try {
                String subject = "Update on Your Concern #" + updatedConcern.getConcernId();
                String statusText = status == ConcernStatus.RESOLVED ? "resolved" : "rejected";

                String htmlBody = String.format("""
                        <p>Dear %s,</p>
                        <p>Your concern regarding "<strong>%s</strong>" has been <strong>%s</strong>.</p>
                        <p><strong>Admin's Response:</strong></p>
                        <p style="padding: 10px; border-left: 3px solid #ccc; font-style: italic;">%s</p>
                        <br><p>Thank you,<br>Payroll Support Team</p>
                        """, 
                        employee.getFirstName(), 
                        updatedConcern.getSubject(), 
                        statusText, 
                        reason);

                emailservice.sendHtmlEmail(employee.getEmail(), subject, htmlBody);
            } catch (MessagingException e) {
                e.printStackTrace();
                System.err.println("Failed to send concern update email to " + employee.getEmail());
            }
        }

        return new RaiseConcernResponseDTO(
                updatedConcern.getConcernId(),
                updatedConcern.getStatus().name(),
                "Concern has been " + (status == ConcernStatus.RESOLVED ? "resolved" : "rejected") + ".",
                updatedConcern.getResolutionDetails());
    }

    
    @Override
    public List<ConcernDetailResponseDTO> getConcernsByOrganization(Long organizationId) {
        return concernRepository.findByOrganization_orgId(organizationId)
                .stream()
                .map(concernMapper::toDetailDTO)
                .toList();
    }

    @Override
    public List<ConcernDetailResponseDTO> getConcernsByEmployee(Long employeeId) {
        return concernRepository.findByRaisedByEmployee_empId(employeeId)
                .stream()
                .map(concernMapper::toDetailDTO)
                .toList();
    }

    @Override
    public List<ConcernDetailResponseDTO> getConcernsByStatus(ConcernStatus  status) {
        return concernRepository.findByStatus(status)
                .stream()
                .map(concernMapper::toDetailDTO)
                .toList();
    }

//    @Override
//    public RaiseConcernResponseDTO resolveConcern(Long concernId) {
//        Concern concern = concernRepository.findById(concernId)
//                .orElseThrow(() -> new ResourceNotFound("Concern not found"));
//
//        concern.setStatus(ConcernStatus.RESOLVED);
//        concern.setResolvedAt(LocalDateTime.now());
//
//        Concern updatedConcern = concernRepository.save(concern);
//
//       
//        Employee employee = updatedConcern.getRaisedByEmployee();
//        if (employee != null && employee.getEmail() != null) {
//            try {
//                String subject = "Your Concern #" + updatedConcern.getConcernId() + " Has Been Resolved";
//                String htmlBody = "<p>Dear " + employee.getFirstName() + " " + employee.getLastName() + ",</p>"
//                        + "<p>Your concern raised on <b>" + updatedConcern.getCreatedAt().toLocalDate() + "</b> "
//                        + "regarding <b>" + updatedConcern.getSubject() + "</b> has been successfully resolved.</p>"
//                        + "<p><b>Resolution Details:</b></p>"
//                        + "<p>" + (updatedConcern.getDescription() != null ? updatedConcern.getDescription() : "N/A") + "</p>"
//                        + "<p>Status: <b>" + updatedConcern.getStatus().name() + "</b></p>"
//                        + "<br><p>Thank you for reaching out.<br>"
//                        + "— Payroll Support Team</p>";
//
//                emailservice.sendHtmlEmail(employee.getEmail(), subject, htmlBody);
//
//            } catch (MessagingException e) {
//                e.printStackTrace();
//                System.err.println("Failed to send concern resolution email to " + employee.getEmail());
//            }
//        }
//
//        return new RaiseConcernResponseDTO(
//                updatedConcern.getConcernId(),
//                updatedConcern.getStatus().name(),
//                "Concern resolved successfully and email notification sent.");
//    }

}
