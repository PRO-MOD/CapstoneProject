package com.aurionpro.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.VendorRegisterRequestDTO;
import com.aurionpro.dto.VendorRegisterResponseDTO;
import com.aurionpro.entity.Vendor;

import lombok.RequiredArgsConstructor;


@Component
@RequiredArgsConstructor
public class VendorMapper {


    private final ModelMapper modelMapper;

  
    public Vendor toEntity(VendorRegisterRequestDTO dto) {
        return modelMapper.map(dto, Vendor.class);
    }

   
    public VendorRegisterResponseDTO toDTO(Vendor vendor) {
        return modelMapper.map(vendor, VendorRegisterResponseDTO.class);
    }

    
    public void updateEntityFromDTO(VendorRegisterRequestDTO dto, Vendor vendor) {
        modelMapper.map(dto, vendor);
    }
}
