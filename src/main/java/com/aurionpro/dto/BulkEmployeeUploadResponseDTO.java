package com.aurionpro.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BulkEmployeeUploadResponseDTO {

	private int successCount;
	private int failureCount;
	private List<String> errors;
}
