package com.aurionpro.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.PayrollEntryResponseDTO;
import com.aurionpro.dto.PayrollEntryUpdateRequestDTO;
import com.aurionpro.entity.PayrollEntry;
@Component
public class PayrollEntryMapper {

    private final ModelMapper modelMapper;

    public PayrollEntryMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public PayrollEntry toEntityPayrollEntry(PayrollEntryUpdateRequestDTO dto) {
        return modelMapper.map(dto, PayrollEntry.class);
    }

    public PayrollEntryResponseDTO toPayrollEntryResponseDTO(PayrollEntry entry) { 
        PayrollEntryResponseDTO response = new PayrollEntryResponseDTO();
        
        response.setPayrollEntryId(entry.getPayrollEntryId());
        
        if (entry.getEmployee() != null) {
            response.setEmpId(entry.getEmployee().getEmpId());
            response.setEmpName(entry.getEmployee().getFirstName() + " " + 
                                     (entry.getEmployee().getLastName() != null ? entry.getEmployee().getLastName() : ""));
        }

        response.setGrossSalary(entry.getGrossSalary() != null ? entry.getGrossSalary() : 0.0);
        response.setBonus(entry.getBonus() != null ? entry.getBonus() : 0.0);
        response.setDeductions(entry.getDeductions() != null ? entry.getDeductions() : 0.0);
        response.setNetSalary(entry.getNetSalary() != null ? entry.getNetSalary() : 0.0);
        response.setStatus(entry.getStatus() != null ? entry.getStatus().name() : "PENDING");
        response.setWorkingHours(entry.getWorkingHours() != null ? entry.getWorkingHours() : 160.0);

        return response;
    }

    public void updateEntityFromDTO(PayrollEntryUpdateRequestDTO updateDTO, PayrollEntry entry) {
        modelMapper.map(updateDTO, entry);
    }
}
