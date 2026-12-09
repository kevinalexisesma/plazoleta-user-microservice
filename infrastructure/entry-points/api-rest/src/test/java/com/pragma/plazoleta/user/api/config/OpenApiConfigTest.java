package com.pragma.plazoleta.user.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigTest {

    @Test
    void shouldDescribeUsersApi() {
        OpenAPI openApi = new OpenApiConfig().usersOpenApi();

        assertThat(openApi.getInfo().getTitle()).isEqualTo("Plazoleta - Users microservice");
        assertThat(openApi.getInfo().getVersion()).isEqualTo("v1");
        assertThat(openApi.getInfo().getDescription()).isNotBlank();
    }
}
