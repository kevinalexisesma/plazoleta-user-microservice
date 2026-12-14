package com.pragma.plazoleta.user.api.handler;

import com.pragma.plazoleta.user.api.dto.LoginRequest;
import com.pragma.plazoleta.user.api.dto.LoginResponse;
import com.pragma.plazoleta.user.usecase.login.LoginUseCase;
import jakarta.servlet.ServletException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class AuthHandler {

    private final LoginUseCase loginUseCase;
    private final RequestBodyReader requestBodyReader;

    public ServerResponse login(ServerRequest request) throws ServletException, IOException {
        LoginRequest loginRequest = requestBodyReader.readBody(request, LoginRequest.class);
        String token = loginUseCase.login(loginRequest.email(), loginRequest.password());

        return ServerResponse.ok()
                .body(new LoginResponse(token));
    }
}
