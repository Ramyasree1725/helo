package com.mineops.entity;

import com.mineops.enums.EnvApprovalStatus;
import com.mineops.enums.EnvMonitoringType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "environmental_records")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EnvironmentalRecordEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "record_code", nullable = false, unique = true, length = 40)
    private String recordCode;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mining_site_id", nullable = false)
    private MiningSiteEntity miningSite;

    @Enumerated(EnumType.STRING)
    @Column(name = "monitoring_type", nullable = false, length = 40)
    private EnvMonitoringType monitoringType;

    @Column(name = "measured_value", nullable = false, precision = 12, scale = 4)
    private BigDecimal measuredValue;

    @Column(name = "measurement_unit", nullable = false, length = 30)
    private String measurementUnit;

    @Column(name = "threshold_limit", nullable = false, precision = 12, scale = 4)
    private BigDecimal thresholdLimit;

    @Column(name = "monitoring_date", nullable = false)
    private LocalDate monitoringDate;

    @Column(name = "recorded_by", nullable = false, length = 120)
    private String recordedBy;

    @Column(name = "approved_by", length = 120)
    private String approvedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false, length = 40)
    @Builder.Default
    private EnvApprovalStatus approvalStatus = EnvApprovalStatus.PENDING_REVIEW;

    @Column(length = 400)
    private String remarks;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
