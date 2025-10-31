package com.aurionpro.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.ConcernDetailResponseDTO;
import com.aurionpro.entity.Concern;

@Component
public class ConcernMapper {

    private final ModelMapper modelMapper;

    public ConcernMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public ConcernDetailResponseDTO toDetailDTO(Concern concern) {
        return ConcernDetailResponseDTO.builder()
                .concernId(concern.getConcernId())
                .employeeName(concern.getRaisedByEmployee().getFirstName() + " " +
                              concern.getRaisedByEmployee().getLastName())
                .employeeEmail(concern.getRaisedByEmployee().getEmail())
                .month(concern.getCreatedAt().getMonthValue())
                .year(concern.getCreatedAt().getYear())
                .status(concern.getStatus().name())
                .concernMessage(concern.getDescription())
                .createdAt(concern.getCreatedAt().toString())
                .resolutionDetails(concern.getResolutionDetails()) 
                .build();
    }
}
