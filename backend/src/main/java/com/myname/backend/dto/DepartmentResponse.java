package com.myname.backend.dto;

public record DepartmentResponse(
        Long id,
        String name,
        String description,
        UserSummary head,
        long memberCount,
        long productCount) {
}
