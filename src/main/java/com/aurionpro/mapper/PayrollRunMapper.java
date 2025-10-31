package com.aurionpro.mapper;

import java.util.ArrayList;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.PayrollRunRequestDTO;
import com.aurionpro.dto.PayrollRunResponseDTO;
import com.aurionpro.entity.PayrollRun;
import com.aurionpro.entity.PayrollRunStatus;
@Component
public class PayrollRunMapper {

    private final ModelMapper modelMapper;
    private final PayrollEntryMapper entryMapper;

    public PayrollRunMapper(ModelMapper modelMapper, PayrollEntryMapper entryMapper) {
        this.modelMapper = modelMapper;
        this.entryMapper = entryMapper;
    }

    public PayrollRun toEntityPayrollRun(PayrollRunRequestDTO request) {
        PayrollRun run = new PayrollRun();
        run.setMonth(Integer.parseInt(request.getBatchMonth().split("-")[1])); // MM
        run.setYear(Integer.parseInt(request.getBatchMonth().split("-")[0]));  // YYYY
        run.setStatus(PayrollRunStatus.INITIATED);
        run.setBatchName(request.getBatchName());
        run.setEntries(new ArrayList<>());
        
        return run;
    }

    public PayrollRunResponseDTO toPayrollRunResponseDTO(PayrollRun payrollRun) {
        if (payrollRun == null) {
            return null;
        }

        PayrollRunResponseDTO response = new PayrollRunResponseDTO();
        
        response.setPayrollRunId(payrollRun.getPayrollId());
       
        response.setBatchMonth(String.format("%02d-%d", payrollRun.getMonth(), payrollRun.getYear()));
        response.setBatchSize(payrollRun.getEntries() != null ? payrollRun.getEntries().size() : 0);
        response.setStatus(payrollRun.getStatus() != null ? payrollRun.getStatus().name() : "INITIATED");
        response.setBatchName(payrollRun.getBatchName());
        response.setRejectionReason(payrollRun.getRejectionReason());


        if (payrollRun.getEntries() != null && !payrollRun.getEntries().isEmpty()) {
            response.setEntries(payrollRun.getEntries().stream()
                    .map(entryMapper::toPayrollEntryResponseDTO)
                    .collect(Collectors.toList()));
        }
        else {
            
            response.setEntries(new ArrayList<>());
        }
        response.setBatchSize(response.getEntries().size());

        return response;
    }
}
