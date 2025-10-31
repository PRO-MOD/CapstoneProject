package com.aurionpro.entity;

import java.time.LocalDate;
import java.util.Set;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "employees")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Employee {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long empId;

	@Column(name = "employee_code", length = 100, unique = true)
	private String employeeCode;

	@Column(name = "first_name", nullable = false, length = 120)
	private String firstName;

	@Column(name = "last_name", length = 120)
	private String lastName;

	@Column(nullable = false, length = 200)
	@Email
	private String email;

	@Pattern(regexp = "^\\+91[6-9]\\d{9}$")
	private String phoneNumber;

	@Column(nullable = false)
	private boolean kycApproved = false;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private KycStatus kycStatus = KycStatus.NOT_UPLOADED;

	@Column(name = "bank_account_number")
	@Pattern(regexp = "^[0-9]{10}$")
	private String bankAccountNumber;

	@Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$")
	private String ifsc;

//	@PastOrPresent
	private LocalDate dateOfJoining;

	@Column(name = "kyc_document_url")
	private String kycDocumentUrl;
	
	@Column(name = "rejection_reason")
    private String rejectionReason;

	@Column(nullable = false)
	private boolean canLogin = false;

	@ManyToOne(fetch = FetchType.LAZY, optional = false) // cascade->none
	@JoinColumn(name = "org_id", referencedColumnName = "orgId", nullable = false)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Organization organization;

	@ManyToOne(fetch = FetchType.LAZY, optional = false) // cascade->none
	@JoinColumn(name = "dept_id", referencedColumnName = "deptId", nullable = false)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Department department;

	@ManyToOne(fetch = FetchType.LAZY, optional = false) // cascade->none
	@JoinColumn(name = "org_role", referencedColumnName = "orgRoleId", nullable = false)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private OrgRole orgRole;

	@OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL) // optional->true,nullable->true
	@JoinColumn(name = "user_id", unique = true)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private User user;

	@OneToMany(mappedBy = "employee", fetch = FetchType.LAZY, cascade = CascadeType.ALL) // orphanremoval=false
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<PayrollEntry> payrollEntries;

}
