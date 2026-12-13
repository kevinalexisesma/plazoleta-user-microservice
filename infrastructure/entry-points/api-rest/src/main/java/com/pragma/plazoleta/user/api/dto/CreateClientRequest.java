package com.pragma.plazoleta.user.api.dto;

public record CreateClientRequest(
        String name,
        String lastName,
        String identityDocument,
        String cellPhone,
        String email,
        String password
) {
}
