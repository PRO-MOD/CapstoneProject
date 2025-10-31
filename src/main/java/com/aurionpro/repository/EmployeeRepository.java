package com.aurionpro.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.entity.Employee;
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long>{

	
	List<Employee> findByDepartmentDeptId(Long departmentId);
   
    
    List<Employee> findByOrganizationOrgIdAndKycApprovedFalse(Long orgId);
    List<Employee> findByOrganizationOrgId(Long orgId);
    
    Employee findByOrganizationOrgIdAndEmpId(Long orgId,Long empId);


	Optional <Employee> findByEmail(String email);
    
   


}
