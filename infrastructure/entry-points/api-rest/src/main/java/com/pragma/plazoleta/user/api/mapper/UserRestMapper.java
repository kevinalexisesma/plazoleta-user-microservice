package com.pragma.plazoleta.user.api.mapper;

import com.pragma.plazoleta.user.api.dto.CreateClientRequest;
import com.pragma.plazoleta.user.api.dto.CreateEmployeeRequest;
import com.pragma.plazoleta.user.api.dto.CreateOwnerRequest;
import com.pragma.plazoleta.user.api.dto.UserResponse;
import com.pragma.plazoleta.user.model.user.User;

public final class UserRestMapper {

    private UserRestMapper() {}

    public static User toDomain(CreateOwnerRequest request) {
        return User.builder()
                .name(request.name())
                .lastName(request.lastName())
                .identityDocument(request.identityDocument())
                .cellPhone(request.cellPhone())
                .birthDate(request.birthDate())
                .email(request.email())
                .password(request.password())
                .build();
    }

    public static User toDomain(CreateEmployeeRequest request) {
        return User.builder()
                .name(request.name())
                .lastName(request.lastName())
                .identityDocument(request.identityDocument())
                .cellPhone(request.cellPhone())
                .email(request.email())
                .password(request.password())
                .restaurantId(request.restaurantId())
                .build();
    }

    public static User toDomain(CreateClientRequest request) {
        return User.builder()
                .name(request.name())
                .lastName(request.lastName())
                .identityDocument(request.identityDocument())
                .cellPhone(request.cellPhone())
                .email(request.email())
                .password(request.password())
                .build();
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getLastName(),
                user.getIdentityDocument(),
                user.getCellPhone(),
                user.getBirthDate(),
                user.getEmail(),
                user.getRole().name(),
                user.getRestaurantId()
        );
    }
}
