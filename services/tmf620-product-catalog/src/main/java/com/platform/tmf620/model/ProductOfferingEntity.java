package com.platform.tmf620.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "product_offering")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductOfferingEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String lifecycleStatus;

    @Column(name = "type", nullable = false)
    private String type;

    @Column(name = "base_type", nullable = false)
    private String baseType;
}
