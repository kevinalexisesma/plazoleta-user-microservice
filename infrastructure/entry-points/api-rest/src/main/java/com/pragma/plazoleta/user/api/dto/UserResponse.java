package com.pragma.plazoleta.user.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserResponse(
        Long id,
        String name,
        String lastName,
        String identityDocument,
        String cellPhone,
        LocalDate birthDate,
        String email,
        String role,
        Long restaurantId
) {
}
