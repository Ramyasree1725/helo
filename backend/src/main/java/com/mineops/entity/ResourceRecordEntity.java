package com.mineops.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "resource_records")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ResourceRecordEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mining_site_id", nullable = false)
    private MiningSiteEntity miningSite;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mineral_id", nullable = false)
    private MineralEntity mineral;

    @Column(name = "estimated_quantity", nullable = false, precision = 19, scale = 2)
    private BigDecimal estimatedQuantity;

    @Column(name = "recorded_production_qty", nullable = false, precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal recordedProductionQty = BigDecimal.ZERO;

    @Column(name = "record_status", nullable = false, length = 40)
    private String recordStatus;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
