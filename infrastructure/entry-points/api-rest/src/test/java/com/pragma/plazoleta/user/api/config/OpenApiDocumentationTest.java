package com.pragma.plazoleta.user.api.config;

import com.pragma.plazoleta.user.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.user.api.error.SecurityErrorHandler;
import com.pragma.plazoleta.user.api.handler.AuthHandler;
import com.pragma.plazoleta.user.api.handler.RequestBodyReader;
import com.pragma.plazoleta.user.api.handler.UserHandler;
import com.pragma.plazoleta.user.api.router.AuthRouterRest;
import com.pragma.plazoleta.user.api.router.UserRouterRest;
import com.pragma.plazoleta.user.usecase.createclient.CreateClientUseCase;
import com.pragma.plazoleta.user.usecase.createemployee.CreateEmployeeUseCase;
import com.pragma.plazoleta.user.usecase.createowner.CreateOwnerUseCase;
import com.pragma.plazoleta.user.usecase.getuserbyid.GetUserByIdUseCase;
import com.pragma.plazoleta.user.usecase.login.LoginUseCase;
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

@SpringBootTest(
        classes = OpenApiDocumentationTest.DocumentationTestApplication.class,
        properties = "jwt.secret=documentation-test-secret-with-32-bytes"
)
class OpenApiDocumentationTest {

    private static final String CREATE_OWNER_OPERATION = "$.paths['/api/v1/users/owners'].post";
    private static final String GET_USER_BY_ID_OPERATION = "$.paths['/api/v1/users/{id}'].get";
    private static final String LOGIN_OPERATION = "$.paths['/api/v1/auth/login'].post";

    @MockitoBean
    private CreateOwnerUseCase createOwnerUseCase;

    @MockitoBean
    private CreateEmployeeUseCase createEmployeeUseCase;

    @MockitoBean
    private CreateClientUseCase createClientUseCase;

    @MockitoBean
    private GetUserByIdUseCase getUserByIdUseCase;

    @MockitoBean
    private LoginUseCase loginUseCase;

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
                .jsonPath(CREATE_OWNER_OPERATION + ".security[0].bearerAuth").exists()
                .jsonPath(CREATE_OWNER_OPERATION + ".responses['400']").exists()
                .jsonPath(CREATE_OWNER_OPERATION + ".responses['401']").exists()
                .jsonPath(CREATE_OWNER_OPERATION + ".responses['403']").exists()
                .jsonPath(CREATE_OWNER_OPERATION + ".responses['409']").exists()
                .jsonPath(CREATE_OWNER_OPERATION + ".responses['500']").exists()
                .jsonPath("$.components.schemas.CreateOwnerRequest.properties.password").exists()
                .jsonPath("$.components.schemas.UserResponse.properties.password").doesNotExist();
    }

    @Test
    void shouldDocumentGetUserByIdOperation() {
        client.get()
                .uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath(GET_USER_BY_ID_OPERATION + ".operationId").isEqualTo("getUserById")
                .jsonPath(GET_USER_BY_ID_OPERATION + ".parameters[0].name").isEqualTo("id")
                .jsonPath(GET_USER_BY_ID_OPERATION + ".parameters[0].in").isEqualTo("path")
                .jsonPath(GET_USER_BY_ID_OPERATION + ".responses['200']").exists()
                .jsonPath(GET_USER_BY_ID_OPERATION + ".security[0].bearerAuth").exists()
                .jsonPath(GET_USER_BY_ID_OPERATION + ".responses['400']").exists()
                .jsonPath(GET_USER_BY_ID_OPERATION + ".responses['401']").exists()
                .jsonPath(GET_USER_BY_ID_OPERATION + ".responses['403']").exists()
                .jsonPath(GET_USER_BY_ID_OPERATION + ".responses['404']").exists()
                .jsonPath(GET_USER_BY_ID_OPERATION + ".responses['500']").exists();
    }

    @Test
    void shouldDocumentLoginOperationWithoutSecurityAndTheBearerScheme() {
        client.get()
                .uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath(LOGIN_OPERATION + ".operationId").isEqualTo("login")
                .jsonPath(LOGIN_OPERATION + ".security").doesNotExist()
                .jsonPath(LOGIN_OPERATION + ".responses['200']").exists()
                .jsonPath(LOGIN_OPERATION + ".responses['400']").exists()
                .jsonPath(LOGIN_OPERATION + ".responses['401']").exists()
                .jsonPath(LOGIN_OPERATION + ".responses['500']").exists()
                .jsonPath("$.components.schemas.LoginResponse.properties.token").exists()
                .jsonPath("$.components.securitySchemes.bearerAuth.scheme").isEqualTo("bearer")
                .jsonPath("$.components.securitySchemes.bearerAuth.bearerFormat").isEqualTo("JWT");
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
    @Import({
            UserRouterRest.class,
            UserHandler.class,
            AuthRouterRest.class,
            AuthHandler.class,
            RequestBodyReader.class,
            GlobalErrorHandler.class,
            SecurityErrorHandler.class,
            SecurityConfig.class,
            OpenApiConfig.class
    })
    static class DocumentationTestApplication {
    }
}
