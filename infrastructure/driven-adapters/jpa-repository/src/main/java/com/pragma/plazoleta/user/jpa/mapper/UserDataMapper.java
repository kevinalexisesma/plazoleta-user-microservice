package com.pragma.plazoleta.user.jpa.mapper;

import com.pragma.plazoleta.user.jpa.role.RoleData;
import com.pragma.plazoleta.user.jpa.user.UserData;
import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.user.User;

public final class UserDataMapper {

    private UserDataMapper() {}

    public static UserData toData(User user, RoleData roleData) {
        return UserData.builder()
                .id(user.getId())
                .name(user.getName())
                .lastName(user.getLastName())
                .identityDocument(user.getIdentityDocument())
                .cellPhone(user.getCellPhone())
                .birthDate(user.getBirthDate())
                .email(user.getEmail())
                .password(user.getPassword())
                .role(roleData)
                .restaurantId(user.getRestaurantId())
                .build();
    }

    public static User toDomain(UserData userData) {
        return User.builder()
                .id(userData.getId())
                .name(userData.getName())
                .lastName(userData.getLastName())
                .identityDocument(userData.getIdentityDocument())
                .cellPhone(userData.getCellPhone())
                .birthDate(userData.getBirthDate())
                .email(userData.getEmail())
                .password(userData.getPassword())
                .role(Role.valueOf(userData.getRole().getName()))
                .restaurantId(userData.getRestaurantId())
                .build();
    }
}
