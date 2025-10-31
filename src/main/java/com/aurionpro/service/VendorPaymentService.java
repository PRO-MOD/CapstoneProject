package com.aurionpro.service;

import java.security.Principal;
import java.util.List;

import com.aurionpro.dto.VendorPaymentRequestDTO;
import com.aurionpro.dto.VendorPaymentResponseDTO;

public interface VendorPaymentService {

    VendorPaymentResponseDTO createPaymentRequest(VendorPaymentRequestDTO dto,Long vendorId);

    List<VendorPaymentResponseDTO> getPaymentsByVendor(Long vendorId);

    VendorPaymentResponseDTO getPaymentById(Long paymentId);

   
    VendorPaymentResponseDTO orgApproveRequest(Long paymentId);
    VendorPaymentResponseDTO orgRejectRequest(Long paymentId, String reason);

    
    VendorPaymentResponseDTO bankApproveRequest(Long paymentId);
    VendorPaymentResponseDTO bankRejectRequest(Long paymentId, String reason);

    List<VendorPaymentResponseDTO> getAllPendingRequestsForBank();

    List<VendorPaymentResponseDTO> getAllRequestsForOrg(Long orgId);
}
