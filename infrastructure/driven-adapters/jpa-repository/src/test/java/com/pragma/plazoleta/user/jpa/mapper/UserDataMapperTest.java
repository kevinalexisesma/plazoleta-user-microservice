package com.pragma.plazoleta.user.jpa.mapper;

import com.pragma.plazoleta.user.jpa.role.RoleData;
import com.pragma.plazoleta.user.jpa.user.UserData;
import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.user.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class UserDataMapperTest {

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
                .role(Role.builder().id(2L).name("OWNER").description("Propietario de restaurante").build())
                .build();

        UserData userData = UserDataMapper.toData(user);

        assertThat(userData).usingRecursiveComparison().isEqualTo(user);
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
                .role(RoleData.builder().id(2L).name("OWNER").description("Propietario de restaurante").build())
                .build();

        User user = UserDataMapper.toDomain(userData);

        assertThat(user).usingRecursiveComparison().isEqualTo(userData);
    }
}
