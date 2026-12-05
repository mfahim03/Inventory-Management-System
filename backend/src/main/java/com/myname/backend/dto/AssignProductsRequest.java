package com.myname.backend.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

/** The complete list of products this staff member should be responsible for (may be empty). */
public record AssignProductsRequest(@NotNull(message = "Product list is required") List<Long> productIds) {
}
