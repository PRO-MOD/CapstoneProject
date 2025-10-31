package com.aurionpro.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayrollRunRequestDTO {

//    private Long orgId;
    private String batchMonth;   
    private String batchName;   
    private Integer batchSize;  
    private List<Long> employeeIds;
}
