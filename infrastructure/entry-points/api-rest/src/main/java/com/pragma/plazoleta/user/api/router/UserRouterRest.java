package com.pragma.plazoleta.user.api.router;

import com.pragma.plazoleta.user.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.user.api.handler.UserHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class UserRouterRest {

    public static final String USERS_PATH = "/api/v1/users";
    public static final String OWNERS_PATH = USERS_PATH + "/owners";
    public static final String USER_BY_ID_PATH = USERS_PATH + "/{id}";

    @Bean
    public RouterFunction<ServerResponse> userRoutes(UserHandler userHandler, GlobalErrorHandler globalErrorHandler) {
        return route()
                .POST(OWNERS_PATH, userHandler::createOwner)
                .onError(Exception.class, globalErrorHandler::handle)
                .build();
    }
}
