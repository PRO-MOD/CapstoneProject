package com.aurionpro.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.entity.Vendor;

@Repository
public interface VendorRepository extends JpaRepository<Vendor, Long> {

	boolean existsByVendorName(String vendorName);

	Vendor findByVendorName(String vendorName);

	List<Vendor> findByOrganizationOrgId(Long orgId);

	Optional<Vendor> findByEmail(String email);
}