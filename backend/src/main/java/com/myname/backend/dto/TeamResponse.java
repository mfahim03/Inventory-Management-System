package com.myname.backend.dto;

import com.myname.backend.model.Role;

import java.util.List;

public record TeamResponse(DepartmentRef department, List<Member> members, List<UserSummary> unassignedStaff) {

    public record DepartmentRef(Long id, String name) {
    }

    public record ProductRef(Long id, String sku, String name) {
    }

    public record Member(Long id, String username, String fullName, Role role, boolean enabled,
                         List<ProductRef> products) {
    }
}
