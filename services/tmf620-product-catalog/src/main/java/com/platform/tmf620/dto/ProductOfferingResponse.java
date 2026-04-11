package com.platform.tmf620.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ProductOfferingResponse {

    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private String currency;
    private String category;
    private String status;

    // TMF standard fields serialized with @ prefix
    @JsonProperty("@type")
    private String type;

    @JsonProperty("@baseType")
    private String baseType;

    @JsonProperty("@schemaLocation")
    private String schemaLocation;
}