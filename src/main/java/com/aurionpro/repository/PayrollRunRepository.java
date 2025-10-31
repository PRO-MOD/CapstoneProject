package com.aurionpro.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.entity.PayrollRun;
import com.aurionpro.entity.PayrollRunStatus;
@Repository
public interface PayrollRunRepository extends JpaRepository<PayrollRun, Long>{

	List<PayrollRun> findByOrganizationOrgId(Long organizationId);
    List<PayrollRun> findByStatus(String status);
    List<PayrollRun> findByOrganizationOrgIdAndStatus(Long organizationId, PayrollRunStatus status);

}
