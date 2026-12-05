package com.myname.backend.dto;

/** userId = null removes the current head. */
public record AssignHeadRequest(Long userId) {
}
