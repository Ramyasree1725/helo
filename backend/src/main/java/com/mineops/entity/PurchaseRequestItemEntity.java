package com.mineops.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "purchase_request_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PurchaseRequestItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_request_id", nullable = false)
    private PurchaseRequestEntity purchaseRequest;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private MaterialEntity material;

    @Column(name = "requested_qty", nullable = false)
    private Integer requestedQty;
}
