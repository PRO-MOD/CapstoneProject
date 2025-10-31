package com.aurionpro.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.CreateDepartmentRequestDTO;
import com.aurionpro.dto.CreateDepartmentResponseDTO;
import com.aurionpro.entity.Department;

@Component
public class DepartmentMapper {

	private final ModelMapper modelMapper;

    public DepartmentMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }
    
    public Department toEntityDepartment(CreateDepartmentRequestDTO dto) {
		return modelMapper.map(dto, Department.class);
	}
	
	public CreateDepartmentResponseDTO toCreateDepartmentResponseDTO(Department dept) {
		return modelMapper.map(dept, CreateDepartmentResponseDTO.class);
	}
}
