package com.aurionpro.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.entity.PayrollEntry;

@Repository
public interface PayrollEntryRepository extends JpaRepository<PayrollEntry, Long> {

	List<PayrollEntry> findByPayrollRunPayrollId(Long payrollRunId);
    List<PayrollEntry> findByEmployeeEmpId(Long employeeId);
	boolean existsByPayrollRun_Organization_OrgIdAndPayrollRun_PayrollId(Long orgId, Long payrollId);

}
