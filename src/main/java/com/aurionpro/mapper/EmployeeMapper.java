package com.aurionpro.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.EmployeeBankApprovalDTO;
import com.aurionpro.dto.EmployeeKycUploadRequestDTO;
import com.aurionpro.dto.EmployeeKycUploadResponseDTO;
import com.aurionpro.entity.Employee;

@Component
public class EmployeeMapper {

    private final ModelMapper modelMapper;

    public EmployeeMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public Employee toEntityEmployee(EmployeeKycUploadRequestDTO dto) {
        Employee emp = new Employee();

       
        if (dto.getName() != null && !dto.getName().trim().isEmpty()) {
            String[] parts = dto.getName().trim().split(" ", 2);
            emp.setFirstName(parts[0]);
            emp.setLastName(parts.length > 1 ? parts[1] : "");
        }

        emp.setEmail(dto.getEmail());
        emp.setPhoneNumber(dto.getPhone());
        emp.setDateOfJoining(java.time.LocalDate.parse(dto.getJoiningDate()));

        return emp;
    }

    public EmployeeKycUploadResponseDTO toKycUploadResponse(Employee emp) {
        EmployeeKycUploadResponseDTO dto = new EmployeeKycUploadResponseDTO();
        dto.setEmpId(emp.getEmpId());
        dto.setName(emp.getFirstName() + " " + (emp.getLastName() != null ? emp.getLastName() : ""));
        dto.setEmail(emp.getEmail());
        dto.setKycStatus(emp.getKycStatus().name());
        dto.setKycDocumentUrl(emp.getKycDocumentUrl());
       
        return dto;
    }
    
    public EmployeeBankApprovalDTO toEmployeeBankApprovalDTO(Employee emp) {
        EmployeeBankApprovalDTO dto = new EmployeeBankApprovalDTO();
        dto.setEmpId(emp.getEmpId());
        dto.setStatus(emp.getKycStatus().name());
        dto.setBankAccountNumber(emp.getBankAccountNumber());
        dto.setIfsc(emp.getIfsc());
        dto.setRemarks(emp.isKycApproved() ? "KYC approved successfully" : "KYC not approved");
        return dto;
    }
    

    public void updateEmployeeFromBankApproval(EmployeeBankApprovalDTO dto, Employee emp) {
        emp.setKycApproved("APPROVED".equalsIgnoreCase(dto.getStatus()));
        emp.setBankAccountNumber(dto.getBankAccountNumber());
        emp.setIfsc(dto.getIfsc());
        emp.setCanLogin(emp.isKycApproved());
    }
}
