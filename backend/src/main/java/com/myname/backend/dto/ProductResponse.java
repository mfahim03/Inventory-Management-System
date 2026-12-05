package com.myname.backend.dto;

import com.myname.backend.model.Product;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        String category,
        int quantity,
        int reorderLevel,
        BigDecimal price,
        boolean lowStock,
        Long departmentId,
        String departmentName,
        List<UserSummary> managers,
        boolean canAdjust) {

    /** canAdjust tells the UI whether the current user may change this product's stock. */
    public static ProductResponse from(Product p, boolean canAdjust) {
        return new ProductResponse(
                p.getId(),
                p.getSku(),
                p.getName(),
                p.getDescription(),
                p.getCategory(),
                p.getQuantity(),
                p.getReorderLevel(),
                p.getPrice(),
                p.getQuantity() <= p.getReorderLevel(),
                p.getDepartment() == null ? null : p.getDepartment().getId(),
                p.getDepartment() == null ? null : p.getDepartment().getName(),
                p.getManagers().stream()
                        .sorted(Comparator.comparing(u -> u.getFullName().toLowerCase()))
                        .map(UserSummary::from)
                        .toList(),
                canAdjust);
    }
}
