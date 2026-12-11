package com.mineops.entity;

import com.mineops.enums.ProductionStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "production_records", indexes = {
    @Index(name = "idx_prod_date", columnList = "production_date"),
    @Index(name = "idx_prod_site", columnList = "mining_site_id")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductionRecordEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(name = "production_ref", nullable = false, unique = true, length = 50)
    private String productionRef;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mining_site_id", nullable = false)
    private MiningSiteEntity miningSite;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mineral_id", nullable = false)
    private MineralEntity mineral;

    @Column(name = "production_date", nullable = false)
    private LocalDate productionDate;

    @Column(name = "shift_name", nullable = false, length = 20)
    private String shiftName;

    @Column(name = "planned_quantity", nullable = false, precision = 19, scale = 2)
    private BigDecimal plannedQuantity;

    @Column(name = "actual_quantity", nullable = false, precision = 19, scale = 2)
    private BigDecimal actualQuantity;

    @Column(name = "variance_quantity", nullable = false, precision = 19, scale = 2)
    private BigDecimal varianceQuantity;

    @Column(name = "measurement_unit", nullable = false, length = 30)
    private String measurementUnit;

    @Column(name = "recorded_by", nullable = false, length = 120)
    private String recordedBy;

    @Column(name = "approved_by", length = 120)
    private String approvedBy;

    @Column(length = 500)
    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private ProductionStatus status = ProductionStatus.SUBMITTED;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
