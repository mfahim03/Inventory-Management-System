package com.myname.backend.dto;

public record AuthResponse(String token, UserResponse user) {
}
