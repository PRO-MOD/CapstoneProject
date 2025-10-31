package com.aurionpro.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.aurionpro.dto.PayrollEntryResponseDTO;
import com.aurionpro.dto.PayrollEntryUpdateRequestDTO;
import com.aurionpro.entity.PayrollEntry;
import com.aurionpro.mapper.PayrollEntryMapper;
import com.aurionpro.repository.PayrollEntryRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
@Transactional
public class PayrollEntryServiceImpl implements PayrollEntryService{


    private final PayrollEntryRepository payrollEntryRepository;
    private final PayrollEntryMapper payrollEntryMapper;

    public PayrollEntryServiceImpl(PayrollEntryRepository payrollEntryRepository,
                                   PayrollEntryMapper payrollEntryMapper) {
        this.payrollEntryRepository = payrollEntryRepository;
        this.payrollEntryMapper = payrollEntryMapper;
    }

    @Override
    public PayrollEntryResponseDTO updatePayrollEntry(Long entryId, PayrollEntryUpdateRequestDTO dto) {
        PayrollEntry entry = payrollEntryRepository.findById(entryId)
                .orElseThrow(() -> new EntityNotFoundException("Payroll Entry not found with ID: " + entryId));

        payrollEntryMapper.updateEntityFromDTO(dto, entry);

        
        double fullMonthHours = 160.0; 
        double monthlyFactor = entry.getWorkingHours() / fullMonthHours;
        double gross = (entry.getBasicSalary() + entry.getHra() + entry.getDa() + entry.getOtherAllowances()) * monthlyFactor - entry.getPf();
        double net = gross +(entry.getBonus() != null ? entry.getBonus() : 0)- (entry.getDeductions() != null ? entry.getDeductions() : 0);

        entry.setGrossSalary(gross);
        entry.setNetSalary(net);

        PayrollEntry updated = payrollEntryRepository.save(entry);
        return payrollEntryMapper.toPayrollEntryResponseDTO(updated);
    }


    @Override
    public List<PayrollEntryResponseDTO> getEntriesByPayrollRunId(Long payrollRunId) {
        return payrollEntryRepository.findByPayrollRunPayrollId(payrollRunId)
                .stream()
                .map(payrollEntryMapper::toPayrollEntryResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PayrollEntryResponseDTO> getEntriesByEmployeeId(Long employeeId) {
        return payrollEntryRepository.findByEmployeeEmpId(employeeId)
                .stream()
                .map(payrollEntryMapper::toPayrollEntryResponseDTO)
                .collect(Collectors.toList());
    }
    @Override
    public boolean belongsToOrganization(Long payrollRunId, Long orgId) {
        return payrollEntryRepository.existsByPayrollRun_Organization_OrgIdAndPayrollRun_PayrollId(orgId, payrollRunId);
    }

}
