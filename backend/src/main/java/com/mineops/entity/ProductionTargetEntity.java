package com.mineops.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "production_targets")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductionTargetEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mining_site_id", nullable = false)
    private MiningSiteEntity miningSite;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mineral_id", nullable = false)
    private MineralEntity mineral;

    @Column(name = "target_month", nullable = false, length = 20)
    private String targetMonth;

    @Column(name = "target_quantity", nullable = false, precision = 19, scale = 2)
    private BigDecimal targetQuantity;

    @Column(name = "measurement_unit", nullable = false, length = 30)
    private String measurementUnit;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
