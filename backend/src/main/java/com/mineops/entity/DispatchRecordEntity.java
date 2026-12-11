package com.mineops.entity;

import com.mineops.enums.DispatchStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "dispatch_records")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DispatchRecordEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dispatch_number", nullable = false, unique = true, length = 40)
    private String dispatchNumber;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "mining_site_id", nullable = false)
    private MiningSiteEntity miningSite;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private TransportVehicleEntity vehicle;

    @Column(name = "mineral_name", nullable = false, length = 100)
    private String mineralName;

    @Column(name = "quantity_tons", nullable = false, precision = 12, scale = 2)
    private BigDecimal quantityTons;

    @Column(nullable = false, length = 200)
    private String destination;

    @Column(name = "dispatch_date", nullable = false)
    private LocalDate dispatchDate;

    @Column(name = "transport_expense", nullable = false, precision = 19, scale = 2)
    private BigDecimal transportExpense;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private DispatchStatus status = DispatchStatus.SCHEDULED;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
