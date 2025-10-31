package com.aurionpro.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.dto.VendorPaymentResponseDTO;
import com.aurionpro.entity.PaymentStatus;
import com.aurionpro.entity.Vendor;
import com.aurionpro.entity.VendorPayment;

@Repository
public interface VendorPaymentRepository extends JpaRepository<VendorPayment, Long> {

	List<VendorPayment> findByVendorVendorId(Long vendorId);

	List<VendorPayment> findByOrganizationOrgId(Long orgId);

	List<VendorPayment> findByStatus(PaymentStatus orgApproved);

	
}
