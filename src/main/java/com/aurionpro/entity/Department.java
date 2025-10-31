package com.aurionpro.entity;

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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Department {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long deptId;
	
	@Column(nullable = false,length=200)
	private String deptName;
	
	@ManyToOne(fetch = FetchType.LAZY,optional = false)//cascade->none
	@JoinColumn(name="org_id",referencedColumnName = "orgId",nullable = false)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Organization organization;
	
	@OneToMany(mappedBy = "department", fetch =FetchType.LAZY,cascade = CascadeType.ALL,orphanRemoval = false)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Employee>employees;
	
	
	
	
}
