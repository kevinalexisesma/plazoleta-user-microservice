package com.pragma.plazoleta.user.jpa.mapper;

import com.pragma.plazoleta.user.jpa.role.RoleData;
import com.pragma.plazoleta.user.model.role.Role;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RoleDataMapperTest {

    @Test
    void shouldMapEveryFieldFromRoleToData() {
        Role role = Role.builder()
                .id(2L)
                .name("OWNER")
                .description("Propietario de restaurante")
                .build();

        RoleData roleData = RoleDataMapper.toData(role);

        assertThat(roleData).usingRecursiveComparison().isEqualTo(role);
    }

    @Test
    void shouldMapEveryFieldFromDataToRole() {
        RoleData roleData = RoleData.builder()
                .id(2L)
                .name("OWNER")
                .description("Propietario de restaurante")
                .build();

        Role role = RoleDataMapper.toDomain(roleData);

        assertThat(role).usingRecursiveComparison().isEqualTo(roleData);
    }

    @Test
    void shouldReturnNullWhenRoleIsNull() {
        assertThat(RoleDataMapper.toData(null)).isNull();
    }

    @Test
    void shouldReturnNullWhenRoleDataIsNull() {
        assertThat(RoleDataMapper.toDomain(null)).isNull();
    }
}
