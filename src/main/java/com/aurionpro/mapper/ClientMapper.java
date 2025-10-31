package com.aurionpro.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.ClientRegisterRequestDTO;
import com.aurionpro.dto.ClientRegisterResponseDTO;
import com.aurionpro.entity.Client;

@Component
public class ClientMapper {

	@Autowired
    private ModelMapper modelMapper;

    public Client toEntity(ClientRegisterRequestDTO dto) {
        Client client = modelMapper.map(dto, Client.class);
        client.setCanLogin(true);  
        return client;
    }

    public ClientRegisterResponseDTO toResponseDTO(Client client) {
        return modelMapper.map(client, ClientRegisterResponseDTO.class);
    }
}
