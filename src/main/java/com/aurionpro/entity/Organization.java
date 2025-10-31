package com.aurionpro.entity;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "organizations")
public class Organization {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long orgId;

	@Column(nullable = false, unique = true, length = 250)
	private String orgName;

	@Email
	@Column(nullable = false, unique = true)
	private String email;

	@Column(nullable = false)
	private boolean verified = false;

	@Column(nullable = false)
	private boolean approvedByBank = false;

	@Column(name = "kyc_document_url")
	private String kycDocumentUrl;

	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private KycStatus kycStatus = KycStatus.NOT_UPLOADED;
	
	@Column(name = "rejection_reason")
    private String rejectionReason;
	
//	@Column(nullable = false, columnDefinition = "DECIMAL(19,2) default 0.00")
//    private double balance = 0.00;

	@PrePersist
	public void prePersist() {
		this.createdAt = LocalDateTime.now();
	}
	
	

	@OneToMany(mappedBy = "organization", fetch = FetchType.LAZY) // cascade->none,orphanRemoavl->false
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<User> users = new HashSet<>();

	@OneToMany(mappedBy = "organization", fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.ALL)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Department> departments = new HashSet<>();

	@OneToMany(mappedBy = "organization", fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.ALL)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<OrgRole> orgRoles = new HashSet<>();

	@OneToMany(mappedBy = "organization", fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.ALL)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Employee> employees = new HashSet<>();

	@OneToMany(mappedBy = "organization", fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.ALL)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Client> clients = new HashSet<>();
	
	
	@OneToMany(mappedBy = "organization", fetch = FetchType.LAZY, orphanRemoval = true,cascade = CascadeType.ALL)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Vendor> vendors=new HashSet<>();
	
	
}
