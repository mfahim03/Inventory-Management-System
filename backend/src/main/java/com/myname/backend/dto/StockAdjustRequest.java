package com.myname.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** A positive number adds stock, a negative number removes stock. */
public record StockAdjustRequest(
        @NotNull(message = "Change is required")
        @Min(value = -1000000, message = "Change is too large")
        @Max(value = 1000000, message = "Change is too large") Integer change) {
}
