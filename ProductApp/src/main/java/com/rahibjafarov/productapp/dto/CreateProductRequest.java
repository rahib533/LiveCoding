package com.rahibjafarov.productapp.dto;

import java.math.BigDecimal;

public record CreateProductRequest(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer count
) {
}
