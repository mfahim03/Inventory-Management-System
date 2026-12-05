package com.myname.backend.dto;

import com.myname.backend.model.User;

public record UserSummary(Long id, String username, String fullName) {

    public static UserSummary from(User u) {
        return new UserSummary(u.getId(), u.getUsername(), u.getFullName());
    }
}
