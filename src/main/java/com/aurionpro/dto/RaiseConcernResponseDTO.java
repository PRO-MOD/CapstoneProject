package com.aurionpro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RaiseConcernResponseDTO {
	private Long concernId;
    private String status;  // OPEN / RESOLVED / REJECTED
    private String message;
    private String resolutionDetails;
}
