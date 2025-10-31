package com.aurionpro.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.PayslipResponseDTO;
import com.aurionpro.entity.PayrollEntry;

@Component
public class PayslipMapper {

    private final ModelMapper mapper;

    public PayslipMapper(ModelMapper mapper) {
        this.mapper = mapper;
    }

    public PayslipResponseDTO toPayslipResponseDTO(PayrollEntry entry) {
        PayslipResponseDTO dto = mapper.map(entry, PayslipResponseDTO.class);

        
        if (entry.getEmployee() != null) {
            dto.setEmployeeId(entry.getEmployee().getEmpId());
            dto.setEmployeeName(entry.getEmployee().getFirstName() + " " + entry.getEmployee().getLastName());

            if (entry.getEmployee().getDepartment() != null) {
                dto.setDepartmentName(entry.getEmployee().getDepartment().getDeptName());
            }

            if (entry.getEmployee().getOrganization() != null) {
                dto.setOrganizationName(entry.getEmployee().getOrganization().getOrgName());
            }
        }

        if (entry.getPayrollRun() != null) {
            dto.setPayrollRunId(entry.getPayrollRun().getPayrollId());
            dto.setMonth(entry.getPayrollRun().getMonth());
        }

        dto.setBasicSalary(entry.getBasicSalary()!=null?entry.getBasicSalary():0.0);
        dto.setHra(entry.getHra()!=null?entry.getHra():0.0);
        dto.setDa(entry.getDa()!=null?entry.getDa():0.0);
        dto.setOtherAllowances(entry.getOtherAllowances()!=null?entry.getOtherAllowances():0.0);
        dto.setPf(entry.getPf() != null ? entry.getPf() : 0.0);
        dto.setBonus(entry.getBonus() != null ? entry.getBonus() : 0.0);
        dto.setGrossSalary(entry.getGrossSalary() != null ? entry.getGrossSalary() : 0.0);
        dto.setDeductions(entry.getDeductions() != null ? entry.getDeductions() : 0.0);
        dto.setNetSalary(entry.getNetSalary() != null ? entry.getNetSalary() : 0.0);

        return dto;
    }
}
