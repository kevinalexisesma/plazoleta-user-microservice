package com.pragma.plazoleta.user.api.dto;

import java.time.LocalDate;

public record UserResponse(
        Long id,
        String name,
        String lastName,
        String identityDocument,
        String cellPhone,
        LocalDate birthDate,
        String email,
        String role
) {
}
