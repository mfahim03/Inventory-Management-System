package com.myname.backend.dto;

import com.myname.backend.model.Role;
import com.myname.backend.model.User;

public record UserResponse(Long id, String username, String fullName, Role role, boolean enabled) {

    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getFullName(), u.getRole(), u.isEnabled());
    }
}
