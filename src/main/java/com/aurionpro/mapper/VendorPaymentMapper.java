package com.aurionpro.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.dto.VendorPaymentRequestDTO;
import com.aurionpro.dto.VendorPaymentResponseDTO;
import com.aurionpro.entity.Vendor;
import com.aurionpro.entity.VendorPayment;
import com.aurionpro.exception.ResourceNotFound;
import com.aurionpro.repository.VendorRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class VendorPaymentMapper {

	 private final ModelMapper modelMapper;
	 private final VendorRepository vendorRepo;

	   
	    public VendorPayment toEntity(VendorPaymentRequestDTO dto,Long vendorId) {
	    	VendorPayment payment= modelMapper.map(dto, VendorPayment.class);
	    	Vendor vendor=vendorRepo.findById(vendorId).orElseThrow(()->new ResourceNotFound("Vendor not found"));
	    	
	    	payment.setVendor(vendor);
	    	payment.setOrganization(vendor.getOrganization());
	    	
	    	return payment;
	    }

	   
	    public VendorPaymentResponseDTO toDTO(VendorPayment payment) {
	        VendorPaymentResponseDTO dto = modelMapper.map(payment, VendorPaymentResponseDTO.class);

	        
	        if (payment.getVendor() != null) {
	            dto.setVendorId(payment.getVendor().getVendorId());
	        }
	        if (payment.getOrganization() != null) {
	            dto.setOrgId(payment.getOrganization().getOrgId());
	        }

	        return dto;
	    }
}
