package com.myname.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "SKU is required")
        @Size(max = 50, message = "SKU must be at most 50 characters") String sku,

        @NotBlank(message = "Name is required")
        @Size(max = 150, message = "Name must be at most 150 characters") String name,

        @Size(max = 500, message = "Description must be at most 500 characters") String description,

        @Size(max = 100, message = "Category must be at most 100 characters") String category,

        @NotNull(message = "Quantity is required")
        @Min(value = 0, message = "Quantity can't be negative") Integer quantity,

        @NotNull(message = "Reorder level is required")
        @Min(value = 0, message = "Reorder level can't be negative") Integer reorderLevel,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.00", message = "Price can't be negative")
        @Digits(integer = 8, fraction = 2, message = "Price can have at most 2 decimal places") BigDecimal price,

        /** Optional: the department that owns this product. */
        Long departmentId) {
}
