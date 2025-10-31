package com.aurionpro.service;

import java.util.List;

import com.aurionpro.dto.PayrollEntryResponseDTO;
import com.aurionpro.dto.PayrollEntryUpdateRequestDTO;

public interface PayrollEntryService {

    PayrollEntryResponseDTO updatePayrollEntry(Long entryId, PayrollEntryUpdateRequestDTO dto);

    List<PayrollEntryResponseDTO> getEntriesByPayrollRunId(Long payrollRunId);

    List<PayrollEntryResponseDTO> getEntriesByEmployeeId(Long employeeId);

	boolean belongsToOrganization(Long payrollRunId, Long orgId);
}
