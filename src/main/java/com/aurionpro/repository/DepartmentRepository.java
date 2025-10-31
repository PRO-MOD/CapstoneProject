package com.aurionpro.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.entity.Department;
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long>{
	List<Department> findByOrganizationOrgId(Long organizationId);
}
