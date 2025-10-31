package com.aurionpro.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.entity.Client;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

	boolean existsByClientName(String clientName);
	
	boolean existsByEmail(String email);

	Client findByClientName(String clientName);

	Optional<Client> findByEmail(String email);

	List<Client> findByOrganizationOrgId(Long orgId);

	Optional<Client> findByClientIdAndOrganizationOrgId(Long clientId, Long orgId);
}
