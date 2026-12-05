package com.myname.backend.dto;

import jakarta.validation.constraints.NotNull;

public record AddMemberRequest(@NotNull(message = "User is required") Long userId) {
}
