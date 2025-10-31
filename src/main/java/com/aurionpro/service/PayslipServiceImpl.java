package com.aurionpro.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aurionpro.config.PayslipPdfGenerator;
import com.aurionpro.dto.PayslipResponseDTO;
import com.aurionpro.entity.Employee;
import com.aurionpro.entity.PayrollEntry;
import com.aurionpro.entity.PayrollRunStatus;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.mapper.PayslipMapper;
import com.aurionpro.notification.EmailService.EmailService;
import com.aurionpro.repository.EmployeeRepository;
import com.aurionpro.repository.PayrollEntryRepository;

import jakarta.mail.MessagingException;

@Service
@Transactional
public class PayslipServiceImpl implements PayslipService {

    private final PayrollEntryRepository payrollEntryRepository;
    private final PayslipMapper payslipMapper;
    private final EmployeeRepository empRepo;
    private final EmailService emailService;

    public PayslipServiceImpl(PayrollEntryRepository payrollEntryRepository,
                              PayslipMapper payslipMapper,EmployeeRepository empRepo,EmailService emailService) {
        this.payrollEntryRepository = payrollEntryRepository;
        this.payslipMapper = payslipMapper;
        this.empRepo=empRepo;
        this.emailService=emailService;
    }

    @Override
    public List<PayslipResponseDTO> getPayslipsByEmployee(Long employeeId) {
        List<PayrollEntry> entries = payrollEntryRepository.findByEmployeeEmpId(employeeId);

        List<PayrollEntry> approvedEntries = entries.stream()
                .filter(entry -> entry.getPayrollRun().getStatus() == PayrollRunStatus.APPROVED)
                .collect(Collectors.toList());

        if (approvedEntries.isEmpty()) {
            throw new ResourceNotFound("No approved payroll entries found for employee ID: " + employeeId);
        }

        return approvedEntries.stream()
                .map(payslipMapper::toPayslipResponseDTO)
                .collect(Collectors.toList());
    }


    @Override
    public PayslipResponseDTO getPayslipByEntryId(Long payrollEntryId) {
        PayrollEntry entry = payrollEntryRepository.findById(payrollEntryId)
                .orElseThrow(() -> new ResourceNotFound(
                        "Payroll entry not found with ID: " + payrollEntryId));

     
        if (entry.getPayrollRun() == null || entry.getPayrollRun().getStatus() == null) {
            throw new IllegalStateException("Payroll run information is missing for this entry.");
        }

        switch (entry.getPayrollRun().getStatus()) {
            case APPROVED:
                return payslipMapper.toPayslipResponseDTO(entry);

            case REJECTED:
                throw new IllegalStateException("Payroll has been rejected. Payslip is not available.");

            default:
                throw new IllegalStateException("Payslip is not available until payroll is approved.");
        }
    }

    @Override
    public PayslipResponseDTO getPayslipByYearAndMonth(Long employeeId, int year, int month) {
        List<PayrollEntry> entries = payrollEntryRepository.findByEmployeeEmpId(employeeId);

        PayrollEntry entry = entries.stream()
                .filter(e -> e.getPayrollRun() != null
                        && e.getPayrollRun().getStatus() == PayrollRunStatus.APPROVED
                        && e.getPayrollRun().getYear() == year
                        && e.getPayrollRun().getMonth() == month)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFound(
                        String.format("No approved payslip found for %d-%02d", year, month)));

        return payslipMapper.toPayslipResponseDTO(entry);
    }
    
    
    @Override
    public ByteArrayInputStream generateAndSendPayslipPdf(Long employeeId, int year, int month) {

        PayslipResponseDTO payslip = getPayslipByYearAndMonth(employeeId, year, month);

        
        byte[] pdfBytes;
        try (ByteArrayInputStream pdfStream = PayslipPdfGenerator.generatePayslipPdf(payslip)) {
            pdfBytes = pdfStream.readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate PDF: " + e.getMessage());
        }

       
        Employee emp = empRepo.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFound("Employee not found"));

        String subject = "Your Payslip for " + year + "-" + month;
        String content = "Dear " + emp.getFirstName() + " " + emp.getLastName() +
                ",<br><br>Please find your payslip attached.<br><br>Regards,<br>Payroll Team";

        try {
            emailService.sendHtmlEmailWithAttachment(emp.getEmail(), subject, content,
                    new ByteArrayResource(pdfBytes),
                    "payslip_" + year + "_" + month + ".pdf");
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send payslip email: " + e.getMessage());
        }

        
        return new ByteArrayInputStream(pdfBytes);
    }

}
