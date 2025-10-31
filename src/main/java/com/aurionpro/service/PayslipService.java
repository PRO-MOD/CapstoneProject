package com.aurionpro.service;

import java.io.ByteArrayInputStream;
import java.util.List;

import com.aurionpro.dto.PayslipResponseDTO;

public interface PayslipService {

	List<PayslipResponseDTO> getPayslipsByEmployee(Long employeeId);

	PayslipResponseDTO getPayslipByEntryId(Long payrollEntryId);

	PayslipResponseDTO getPayslipByYearAndMonth(Long employeeId, int year, int month);
	
	ByteArrayInputStream generateAndSendPayslipPdf(Long employeeId, int year, int month);

}
