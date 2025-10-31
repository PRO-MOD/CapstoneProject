package com.aurionpro.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.ClientInvoiceRequestDTO;
import com.aurionpro.dto.ClientInvoiceResponseDTO;
import com.aurionpro.entity.ClientInvoice;

import lombok.Data;

@Component
@Data
public class ClientInvoiceMapper {

	private final ModelMapper modelMapper;

	public ClientInvoice toEntity(ClientInvoiceRequestDTO dto) {
		ClientInvoice invoice = modelMapper.map(dto, ClientInvoice.class);
		return invoice;
	}

	public ClientInvoiceResponseDTO toResponseDTO(ClientInvoice entity) {
		ClientInvoiceResponseDTO dto = modelMapper.map(entity, ClientInvoiceResponseDTO.class);
		if (entity.getClient() != null) {
			dto.setClientId(entity.getClient().getClientId());
			dto.setClientName(entity.getClient().getClientName());
		}
		if (entity.getOrganization() != null) {
			dto.setOrgId(entity.getOrganization().getOrgId());
			dto.setOrgName(entity.getOrganization().getOrgName());
		}
		return dto;
	}
}
