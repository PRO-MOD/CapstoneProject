package com.aurionpro.entity;

import java.time.LocalDateTime;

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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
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
@Table(name="concerns")
public class Concern {

	 @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
	 private Long concernId;
	
	 @ManyToOne(fetch = FetchType.LAZY, optional = false)//cascade->none
	 @JoinColumn(name = "organization_id", nullable = false)
	 @ToString.Exclude
	 @EqualsAndHashCode.Exclude
	 private Organization organization;
	
	 @ManyToOne(fetch = FetchType.LAZY)//optional=true,nullable=true,cascade->none
	 @JoinColumn(name = "raised_by_user_id")
	 @ToString.Exclude
	 @EqualsAndHashCode.Exclude
	 private User raisedByUser;
	 
	 @ManyToOne(fetch = FetchType.LAZY)//optional=true,nullable=true,cascade->none
	 @JoinColumn(name = "raised_by_employee_id")
	 @ToString.Exclude
	 @EqualsAndHashCode.Exclude
	 private Employee raisedByEmployee;
	 
	 @Column(nullable = false)
	 private String subject;
	 
	 @Column(columnDefinition = "TEXT")
	 private String description;

	 @Enumerated(EnumType.STRING)
	 private ConcernStatus status = ConcernStatus.RAISED;
	 
	 @Column(name = "created_at", updatable = false)
	 private LocalDateTime createdAt;
	 
	 @Column(name = "resolved_at")
	 private LocalDateTime resolvedAt;
	 
	 @Column(name = "resolution_details")
	    private String resolutionDetails;
	 
	 @PrePersist
	    public void prePersist() {
	        this.createdAt = LocalDateTime.now();
	    }
	 
	
}
