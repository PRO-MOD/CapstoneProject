package com.aurionpro.service;

import java.util.List;
import java.util.stream.Collectors;


import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aurionpro.dto.CreateDepartmentRequestDTO;
import com.aurionpro.dto.CreateDepartmentResponseDTO;
import com.aurionpro.entity.Department;
import com.aurionpro.entity.Organization;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.exception.UserApiException;
import com.aurionpro.mapper.DepartmentMapper;
import com.aurionpro.repository.DepartmentRepository;
import com.aurionpro.repository.OrganizationRepository;
import com.aurionpro.security.CustomUserDetailsService;

@Service
@Transactional
public class DepartmentServiceImpl implements DepartmentService {

	private final DepartmentRepository deptRepo;
	private final OrganizationRepository orgRepo;
	private final DepartmentMapper deptMapper;
	private final CustomUserDetailsService customUserDetailsService;

	public DepartmentServiceImpl(DepartmentRepository deptRepo, OrganizationRepository orgRepo,
			DepartmentMapper deptMapper,CustomUserDetailsService customUserDetailsService) {
		this.deptMapper = deptMapper;
		this.orgRepo = orgRepo;
		this.deptRepo = deptRepo;
		this.customUserDetailsService=customUserDetailsService;
	}

	@Override
	public CreateDepartmentResponseDTO createDepartment(CreateDepartmentRequestDTO dto,Organization org) {
		

		Department department = deptMapper.toEntityDepartment(dto);
		department.setOrganization(org);

		Department savedDept = deptRepo.save(department);

		return deptMapper.toCreateDepartmentResponseDTO(savedDept);
	}

	@Override
	public List<CreateDepartmentResponseDTO> getAllDepartments(Long orgId) {
		List<Department> all = deptRepo.findByOrganizationOrgId(orgId);
		return all.stream().map(deptMapper::toCreateDepartmentResponseDTO).collect(Collectors.toList());

	}
	
	
	@Override
	public void deleteDepartment(Long id, String adminEmail) {
		Organization adminOrg = orgRepo.findByEmail(adminEmail)
                .orElseThrow(() -> new ResourceNotFound("Admin organization not found."));

        Department department = deptRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Department not found with ID: " + id));

       
        if (!department.getOrganization().getOrgId().equals(adminOrg.getOrgId())) {
            throw new UserApiException(HttpStatus.FORBIDDEN, "You can only delete departments from your own organization.");
        }

        try {
            deptRepo.delete(department);
        } catch (DataIntegrityViolationException ex) {
           
            throw new UserApiException(HttpStatus.CONFLICT, 
                "Cannot delete department. It is currently assigned to one or more employees. Please reassign them first.");
        }
	}
	
	

}
