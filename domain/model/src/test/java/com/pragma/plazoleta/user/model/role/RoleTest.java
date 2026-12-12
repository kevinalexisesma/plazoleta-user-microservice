package com.pragma.plazoleta.user.model.role;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RoleTest {

    @Test
    void shouldKeepTheRoleNamesSharedWithOtherSystems() {
        assertThat(Role.values())
                .extracting(Role::name)
                .containsExactlyInAnyOrder("ADMIN", "OWNER", "EMPLOYEE", "CLIENT");
    }
}
