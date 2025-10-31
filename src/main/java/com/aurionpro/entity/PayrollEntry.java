package com.aurionpro.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name="payroll_entries")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class PayrollEntry {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long payrollEntryId;
	
	@ManyToOne(fetch = FetchType.LAZY,optional = false)//cascade->none
	@JoinColumn(name="payroll_run_id",referencedColumnName = "payrollId",nullable = false)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private PayrollRun payrollRun;
	
	@ManyToOne(fetch = FetchType.LAZY,optional = false)//cascade->none
	@JoinColumn(name="employee_id",nullable = false)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Employee employee;
	
	private Double basicSalary;
    private Double hra;
    private Double da;
    private Double pf;
    private Double otherAllowances;
    
    private Double grossSalary;
    private Double deductions;
    private Double netSalary;
    private Double bonus;
    
    private Double workingHours=160.0;

    @Column(length = 10)
    @Enumerated(EnumType.STRING)
    private PayrollEntryStatus status = PayrollEntryStatus.PENDING;
}
