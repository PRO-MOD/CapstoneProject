package com.aurionpro.service;

import java.util.List;

import com.aurionpro.dto.VendorRegisterRequestDTO;
import com.aurionpro.dto.VendorRegisterResponseDTO;

public interface VendorService {

    VendorRegisterResponseDTO registerVendor(VendorRegisterRequestDTO dto, Long orgId);

    List<VendorRegisterResponseDTO> getAllVendors(Long orgId);

    VendorRegisterResponseDTO getVendorById(Long vendorId);

    VendorRegisterResponseDTO updateVendor(Long vendorId, VendorRegisterRequestDTO dto);

    void deleteVendor(Long vendorId);
}

