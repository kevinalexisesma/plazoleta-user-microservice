package com.pragma.plazoleta.user.jpa.mapper;

import com.pragma.plazoleta.user.jpa.role.RoleData;
import com.pragma.plazoleta.user.model.role.Role;

public final class RoleDataMapper {

    private RoleDataMapper() {}

    public static RoleData toData(Role role) {
        if (role == null) {
            return null;
        }
        return RoleData.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .build();
    }

    public static Role toDomain(RoleData roleData) {
        if (roleData == null) {
            return null;
        }
        return Role.builder()
                .id(roleData.getId())
                .name(roleData.getName())
                .description(roleData.getDescription())
                .build();
    }
}
