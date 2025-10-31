package com.aurionpro.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.entity.ClientInvoice;

@Repository
public interface ClientInvoiceRepository extends JpaRepository<ClientInvoice, Long> {
    
    List<ClientInvoice> findByClientClientId(Long clientId);
    List<ClientInvoice> findByOrganizationOrgId(Long orgId);
}