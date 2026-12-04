package com.myname.backend.dto;

import com.myname.backend.model.Product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        String category,
        int quantity,
        int reorderLevel,
        BigDecimal price,
        boolean lowStock) {

    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getSku(),
                p.getName(),
                p.getDescription(),
                p.getCategory(),
                p.getQuantity(),
                p.getReorderLevel(),
                p.getPrice(),
                p.getQuantity() <= p.getReorderLevel());
    }
}
