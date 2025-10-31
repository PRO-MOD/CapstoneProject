package com.aurionpro.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.entity.OrgRole;
@Repository
public interface OrgRoleRepository extends JpaRepository<OrgRole, Long>{

	List<OrgRole> findByOrganizationOrgId(Long orgId);
	//List<OrgRole> findByDepartmentDeptId(Long deptId);

}
