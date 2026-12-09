package com.pragma.plazoleta.user.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String API_TITLE = "Plazoleta - Users microservice";
    private static final String API_VERSION = "v1";
    private static final String API_DESCRIPTION = "Manages the food court user accounts and their roles";

    @Bean
    public OpenAPI usersOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title(API_TITLE)
                        .version(API_VERSION)
                        .description(API_DESCRIPTION));
    }
}
