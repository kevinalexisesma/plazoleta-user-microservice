package com.pragma.plazoleta.user.jpa.mapper;

import com.pragma.plazoleta.user.jpa.role.RoleData;
import com.pragma.plazoleta.user.jpa.user.UserData;
import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.user.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class UserDataMapperTest {

    private static final RoleData OWNER_ROLE_DATA = RoleData.builder()
            .id(2L)
            .name(Role.OWNER.name())
            .description("Propietario de restaurante")
            .build();

    @Test
    void shouldMapEveryFieldFromUserToData() {
        User user = User.builder()
                .id(1L)
                .name("Ana")
                .lastName("Diaz")
                .identityDocument("1090123456")
                .cellPhone("+573005698325")
                .birthDate(LocalDate.of(1995, 4, 10))
                .email("ana.diaz@mail.com")
                .password("$2a$10$hashedSecret")
                .role(Role.OWNER)
                .restaurantId(3L)
                .build();

        UserData userData = UserDataMapper.toData(user, OWNER_ROLE_DATA);

        assertThat(userData).usingRecursiveComparison().ignoringFields("role").isEqualTo(user);
        assertThat(userData.getRole()).isSameAs(OWNER_ROLE_DATA);
    }

    @Test
    void shouldMapEveryFieldFromDataToUser() {
        UserData userData = UserData.builder()
                .id(1L)
                .name("Ana")
                .lastName("Diaz")
                .identityDocument("1090123456")
                .cellPhone("+573005698325")
                .birthDate(LocalDate.of(1995, 4, 10))
                .email("ana.diaz@mail.com")
                .password("$2a$10$hashedSecret")
                .role(OWNER_ROLE_DATA)
                .restaurantId(3L)
                .build();

        User user = UserDataMapper.toDomain(userData);

        assertThat(user).usingRecursiveComparison().ignoringFields("role").isEqualTo(userData);
        assertThat(user.getRole()).isEqualTo(Role.OWNER);
    }
}
