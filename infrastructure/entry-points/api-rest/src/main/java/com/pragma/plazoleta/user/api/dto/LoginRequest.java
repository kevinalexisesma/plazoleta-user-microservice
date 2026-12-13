package com.pragma.plazoleta.user.api.dto;

public record LoginRequest(
        String email,
        String password
) {
}
