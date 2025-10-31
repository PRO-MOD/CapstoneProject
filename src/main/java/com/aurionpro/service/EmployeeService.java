package com.aurionpro.service;

import java.security.Principal;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.aurionpro.dto.BulkEmployeeUploadResponseDTO;
import com.aurionpro.dto.EmployeeBankApprovalDTO;
import com.aurionpro.dto.EmployeeKycUploadRequestDTO;
import com.aurionpro.dto.EmployeeKycUploadResponseDTO;
import com.aurionpro.entity.Organization;

public interface EmployeeService {

	EmployeeKycUploadResponseDTO createEmployee(EmployeeKycUploadRequestDTO dto, MultipartFile kycFile,
			Organization org);

	BulkEmployeeUploadResponseDTO bulkCreateEmployees(MultipartFile csvFile, MultipartFile zipFile, Organization org);

	List<EmployeeKycUploadResponseDTO> getPendingKycRequests(Long orgId);

	List<EmployeeKycUploadResponseDTO> getAllKycRequests(Long orgId);

	EmployeeBankApprovalDTO approveEmployeeKyc(Long employeeId);

	EmployeeKycUploadResponseDTO rejectEmployeeKyc(Long employeeId,String reason);

	List<EmployeeKycUploadResponseDTO> getEmployeesByOrganization(Long orgId);

	EmployeeKycUploadResponseDTO getEmployeeById(Long empId, Principal principal);

	// EmployeeKycUploadResponseDTO updateEmployee(Long empId,
	// EmployeeKycUploadRequestDTO dto, MultipartFile kycFile, Organization org);

	void deleteEmployee(Long empId, Principal principal);

}
