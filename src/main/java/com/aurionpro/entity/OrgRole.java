package com.aurionpro.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name="org_roles")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class OrgRole {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long orgRoleId;
	
	@Column(nullable = false,length=200)
	private String orgRoleName;
	
	@Column(name="basic_salary")
	private Double basicSalary;
	
	private Double hra;
	
	private Double da;
	
	private Double pf;
	
	@Column(name = "other_allowances")
	private Double otherAllowances;
	
	@ManyToOne(fetch = FetchType.LAZY,optional = false)//cascade->none
	@JoinColumn(name="org_id", referencedColumnName = "orgId",nullable = false)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Organization organization;
	
	@OneToMany(mappedBy = "orgRole",fetch = FetchType.LAZY,orphanRemoval = false,cascade = CascadeType.ALL)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Employee>employees=new HashSet<>();
	

	
}
