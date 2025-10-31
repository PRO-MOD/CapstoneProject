package com.aurionpro.service;

import java.util.List;

import com.aurionpro.dto.CreateDepartmentRequestDTO;
import com.aurionpro.dto.CreateDepartmentResponseDTO;
import com.aurionpro.entity.Organization;

public interface DepartmentService {

	CreateDepartmentResponseDTO createDepartment(CreateDepartmentRequestDTO dto,Organization org);
	
	List<CreateDepartmentResponseDTO>getAllDepartments(Long orgId);
	
	void deleteDepartment(Long id, String adminEmail);
}
