package com.mineops.entity;

import com.mineops.enums.SiteStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "mining_sites", indexes = @Index(name = "idx_site_code", columnList = "site_code"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MiningSiteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "site_code", nullable = false, unique = true, length = 30)
    private String siteCode;

    @Column(name = "site_name", nullable = false, length = 150)
    private String siteName;

    @Column(name = "site_address", nullable = false, length = 255)
    private String siteAddress;

    @Column(name = "mining_category", nullable = false, length = 80)
    private String miningCategory;

    @Column(name = "site_manager_name", length = 120)
    private String siteManagerName;

    @Column(name = "registration_details", length = 180)
    private String registrationDetails;

    @Enumerated(EnumType.STRING)
    @Column(name = "operational_status", nullable = false, length = 30)
    @Builder.Default
    private SiteStatus operationalStatus = SiteStatus.ACTIVE;

    @Column(name = "establishment_date")
    private LocalDate establishmentDate;

    @Column(name = "contact_info", length = 120)
    private String contactInfo;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
