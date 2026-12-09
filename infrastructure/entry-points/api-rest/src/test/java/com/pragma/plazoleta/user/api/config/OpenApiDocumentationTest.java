package com.pragma.plazoleta.user.api.config;

import com.pragma.plazoleta.user.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.user.api.handler.UserHandler;
import com.pragma.plazoleta.user.api.router.UserRouterRest;
import com.pragma.plazoleta.user.usecase.createowner.CreateOwnerUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(classes = OpenApiDocumentationTest.DocumentationTestApplication.class)
class OpenApiDocumentationTest {

    private static final String CREATE_OWNER_OPERATION = "$.paths['/api/v1/users/owners'].post";

    @MockitoBean
    private CreateOwnerUseCase createOwnerUseCase;

    @Autowired
    private WebApplicationContext context;

    private RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void shouldDocumentCreateOwnerOperation() {
        client.get()
                .uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.info.title").isEqualTo("Plazoleta - Users microservice")
                .jsonPath(CREATE_OWNER_OPERATION + ".operationId").isEqualTo("createOwner")
                .jsonPath(CREATE_OWNER_OPERATION + ".responses['201']").exists()
                .jsonPath(CREATE_OWNER_OPERATION + ".responses['400']").exists()
                .jsonPath(CREATE_OWNER_OPERATION + ".responses['409']").exists()
                .jsonPath(CREATE_OWNER_OPERATION + ".responses['500']").exists()
                .jsonPath("$.components.schemas.CreateOwnerRequest.properties.password").exists()
                .jsonPath("$.components.schemas.UserResponse.properties.password").doesNotExist();
    }

    @Test
    void shouldServeSwaggerUi() {
        client.get()
                .uri("/swagger-ui/index.html")
                .exchange()
                .expectStatus().isOk();
    }

    @Configuration
    @EnableAutoConfiguration
    @Import({UserRouterRest.class, UserHandler.class, GlobalErrorHandler.class, OpenApiConfig.class})
    static class DocumentationTestApplication {
    }
}
