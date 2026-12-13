package com.pragma.plazoleta.user.api.handler;

import com.pragma.plazoleta.user.api.error.ApiErrorMessage;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.ServerRequest;

import java.security.Principal;

public final class AuthenticatedUserReader {

    private AuthenticatedUserReader() {}

    public static Long readUserId(ServerRequest request) {
        Principal principal = request.principal()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, ApiErrorMessage.MISSING_USER.getMessage()));
        return Long.valueOf(principal.getName());
    }
}
