package com.pragma.plazoleta.user.api.mapper;

import com.pragma.plazoleta.user.api.dto.CreateOwnerRequest;
import com.pragma.plazoleta.user.api.dto.UserResponse;
import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.user.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class UserRestMapperTest {

    @Test
    void shouldMapEveryRequestFieldToUserWithoutIdAndRole() {
        CreateOwnerRequest request = new CreateOwnerRequest(
                "Ana",
                "Diaz",
                "1090123456",
                "+573005698325",
                LocalDate.of(1995, 4, 10),
                "ana.diaz@mail.com",
                "secret123"
        );

        User user = UserRestMapper.toDomain(request);

        assertThat(user)
                .usingRecursiveComparison()
                .ignoringFields("id", "role")
                .isEqualTo(request);
        assertThat(user.getId()).isNull();
        assertThat(user.getRole()).isNull();
    }

    @Test
    void shouldMapEveryUserFieldToResponseWithRoleName() {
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

        UserResponse response = UserRestMapper.toResponse(user);

        assertThat(response)
                .usingRecursiveComparison()
                .ignoringFields("role")
                .isEqualTo(user);
        assertThat(response.role()).isEqualTo("OWNER");
    }
}
