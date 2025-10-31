package com.aurionpro.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.entity.KycStatus;
import com.aurionpro.entity.Organization;
@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long>{
	Optional<Organization> findByEmail(String email);

	boolean existsByEmail(String email);
	
	List<Organization> findByKycStatus(KycStatus status);
	
	

	
}
