package com.aurionpro.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.CreateOrgRoleRequestDTO;
import com.aurionpro.dto.CreateOrgRoleResponseDTO;
import com.aurionpro.entity.OrgRole;

@Component
public class OrgRoleMapper {

    private final ModelMapper modelMapper;

    public OrgRoleMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public OrgRole toEntityOrgRole(CreateOrgRoleRequestDTO dto) {
        return modelMapper.map(dto, OrgRole.class);
    }

    public CreateOrgRoleResponseDTO toCreateOrgResponseDTO(OrgRole orgRole) {
        return modelMapper.map(orgRole, CreateOrgRoleResponseDTO.class);
    }
}
