package com.pragma.plazoleta.user.api.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateOwnerRequest(
        @Size(max = FieldLength.NAME) String name,
        @Size(max = FieldLength.LAST_NAME) String lastName,
        @Size(max = FieldLength.IDENTITY_DOCUMENT) String identityDocument,
        String cellPhone,
        LocalDate birthDate,
        @Size(max = FieldLength.EMAIL) String email,
        String password
) {
}
