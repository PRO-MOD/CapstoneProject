package com.aurionpro.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConcernDetailResponseDTO {
    private Long concernId;
    private String employeeName;
    private String employeeEmail;
    private int month;
    private int year;
    private String status;
    private String concernMessage;
    private String createdAt;
    private String resolutionDetails; 
}
