package com.aurionpro.service;

import java.util.List;

import com.aurionpro.dto.ClientRegisterRequestDTO;
import com.aurionpro.dto.ClientRegisterResponseDTO;

public interface ClientService {

	ClientRegisterResponseDTO registerClient(ClientRegisterRequestDTO dto, Long orgId);

	List<ClientRegisterResponseDTO> getAllClients(Long orgId);

	ClientRegisterResponseDTO getClientById(Long clientId, Long orgId);

	ClientRegisterResponseDTO updateClient(Long clientId, ClientRegisterRequestDTO dto, Long orgId);

	void deleteClient(Long clientId, Long orgId);
}
