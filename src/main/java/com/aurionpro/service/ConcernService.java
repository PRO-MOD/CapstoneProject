package com.aurionpro.service;

import java.util.List;

import com.aurionpro.dto.ConcernDetailResponseDTO;
import com.aurionpro.dto.RaiseConcernRequestDTO;
import com.aurionpro.dto.RaiseConcernResponseDTO;
import com.aurionpro.entity.ConcernStatus;

public interface ConcernService {
	RaiseConcernResponseDTO raiseConcern(RaiseConcernRequestDTO dto, Long empId);

	List<ConcernDetailResponseDTO> getConcernsByOrganization(Long organizationId);

	List<ConcernDetailResponseDTO> getConcernsByEmployee(Long employeeId);

	List<ConcernDetailResponseDTO> getConcernsByStatus(ConcernStatus status);

//	RaiseConcernResponseDTO resolveConcern(Long concernId);
	
	RaiseConcernResponseDTO updateConcernStatus(Long concernId, ConcernStatus status, String reason);
}
