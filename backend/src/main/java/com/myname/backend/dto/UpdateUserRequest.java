package com.myname.backend.dto;

import com.myname.backend.model.Role;

public record UpdateUserRequest(Role role, Boolean enabled) {
}
