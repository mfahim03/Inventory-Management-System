package com.myname.backend.dto;

import java.util.List;

public record ReportResponse(
        String period,
        String scope,
        String from,
        String to,
        Summary summary,
        List<Bucket> buckets,
        List<ProductActivity> topProducts,
        List<StaffActivity> staff,
        List<LowStockItem> lowStock) {

    public record Summary(long stockIn, long stockOut, long net, long adjustments,
                          long totalProducts, long lowStockCount, long outOfStockCount) {
    }

    public record Bucket(String label, long stockIn, long stockOut) {
    }

    public record ProductActivity(String sku, String name, long stockIn, long stockOut) {
    }

    public record StaffActivity(String name, long adjustments, long stockIn, long stockOut) {
    }

    public record LowStockItem(String sku, String name, int quantity, int reorderLevel) {
    }
}
