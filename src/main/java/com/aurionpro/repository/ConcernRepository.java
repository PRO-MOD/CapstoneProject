package com.aurionpro.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.entity.Concern;
import com.aurionpro.entity.ConcernStatus;

@Repository
public interface ConcernRepository extends JpaRepository<Concern, Long> {

	List<Concern> findByOrganization_orgId(Long organizationId);

	List<Concern> findByRaisedByEmployee_empId(Long employeeId);

	List<Concern> findByStatus(ConcernStatus  status);
}
