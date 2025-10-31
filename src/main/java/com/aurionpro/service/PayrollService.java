package com.aurionpro.service;

import java.security.Principal;
import java.util.List;

import com.aurionpro.dto.PayrollRunRequestDTO;
import com.aurionpro.dto.PayrollRunResponseDTO;
import com.aurionpro.entity.Organization;

public interface PayrollService {

    PayrollRunResponseDTO createPayrollRun(PayrollRunRequestDTO dto,Organization org);

    PayrollRunResponseDTO getPayrollRunById(Long payrollRunId,Principal principal);

    List<PayrollRunResponseDTO> getAllPayrollRunsByOrganization(Long organizationId);

   
    List<PayrollRunResponseDTO> getPendingPayrollsByOrganization(Long organizationId);

    void approvePayrollRun(Long payrollRunId);

    void rejectPayrollRun(Long payrollRunId,String reason);
}
