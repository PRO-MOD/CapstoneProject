package com.aurionpro.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.BankApprovalRequestDTO;
import com.aurionpro.dto.BankApprovalResponseDTO;
import com.aurionpro.entity.Organization;

@Component
public class BankApprovalMapper {

	private final ModelMapper modelMapper;

    public BankApprovalMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public BankApprovalResponseDTO toResponseDTO(Organization org) {
        return modelMapper.map(org, BankApprovalResponseDTO.class);
    }

    public Organization toEntity(BankApprovalRequestDTO requestDTO) {
        return modelMapper.map(requestDTO, Organization.class);
    }
}
