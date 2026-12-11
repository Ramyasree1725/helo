package com.mineops.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "material_categories")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MaterialCategoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 255)
    private String description;
}
