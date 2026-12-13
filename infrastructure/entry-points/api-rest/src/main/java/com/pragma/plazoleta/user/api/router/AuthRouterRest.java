package com.pragma.plazoleta.user.api.router;

import com.pragma.plazoleta.user.api.dto.LoginRequest;
import com.pragma.plazoleta.user.api.dto.LoginResponse;
import com.pragma.plazoleta.user.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.user.api.handler.AuthHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class AuthRouterRest {

    public static final String LOGIN_PATH = "/api/v1/auth/login";

    private static final String AUTHENTICATION_TAG = "Authentication";

    @Bean
    @RouterOperation(
            path = LOGIN_PATH,
            method = RequestMethod.POST,
            operation = @Operation(
                    operationId = "login",
                    summary = "Log in with email and password to get an access token",
                    tags = AUTHENTICATION_TAG,
                    requestBody = @RequestBody(
                            required = true,
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = LoginRequest.class)
                            )
                    ),
                    responses = {
                            @ApiResponse(
                                    responseCode = "200",
                                    description = "Valid credentials, the response has the access token",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = LoginResponse.class)
                                    )
                            ),
                            @ApiResponse(
                                    responseCode = "400",
                                    description = "Missing email or password, or malformed request body",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                            schema = @Schema(implementation = ProblemDetail.class)
                                    )
                            ),
                            @ApiResponse(
                                    responseCode = "401",
                                    description = "Invalid credentials",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                            schema = @Schema(implementation = ProblemDetail.class)
                                    )
                            ),
                            @ApiResponse(
                                    responseCode = "500",
                                    description = "Unexpected error",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                                            schema = @Schema(implementation = ProblemDetail.class)
                                    )
                            )
                    }
            )
    )
    public RouterFunction<ServerResponse> authRoutes(AuthHandler authHandler, GlobalErrorHandler globalErrorHandler) {
        return route()
                .POST(LOGIN_PATH, authHandler::login)
                .onError(Exception.class, globalErrorHandler::handle)
                .build();
    }
}
