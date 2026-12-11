package com.mineops.entity;

import com.mineops.enums.MineralClassification;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "minerals")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MineralEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "resource_code", nullable = false, unique = true, length = 40)
    private String resourceCode;

    @Column(name = "mineral_name", nullable = false, length = 120)
    private String mineralName;

    @Column(name = "mineral_category", nullable = false, length = 80)
    private String mineralCategory;

    @Column(name = "measurement_unit", nullable = false, length = 30)
    private String measurementUnit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private MineralClassification classification;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
