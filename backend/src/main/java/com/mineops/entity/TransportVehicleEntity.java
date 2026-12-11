package com.mineops.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "transport_vehicles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransportVehicleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vehicle_code", nullable = false, unique = true, length = 40)
    private String vehicleCode;

    @Column(name = "registration_number", nullable = false, unique = true, length = 50)
    private String registrationNumber;

    @Column(name = "vehicle_type", nullable = false, length = 80)
    private String vehicleType;

    @Column(name = "capacity_tons", nullable = false, precision = 10, scale = 2)
    private BigDecimal capacityTons;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "assigned_site_id", nullable = false)
    private MiningSiteEntity assignedSite;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "AVAILABLE";
}
