package com.pragma.plazoleta.user.api.handler;

import com.pragma.plazoleta.user.api.dto.CreateOwnerRequest;
import com.pragma.plazoleta.user.api.mapper.UserRestMapper;
import com.pragma.plazoleta.user.api.router.UserRouterRest;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.usecase.createowner.CreateOwnerUseCase;
import jakarta.servlet.ServletException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;

@Component
@RequiredArgsConstructor
public class UserHandler {

    private static final String MISSING_BODY_MESSAGE = "Request body is missing";

    private final CreateOwnerUseCase createOwnerUseCase;

    public ServerResponse createOwner(ServerRequest request) throws ServletException, IOException {
        CreateOwnerRequest createOwnerRequest = readBody(request, CreateOwnerRequest.class);
        User savedOwner = createOwnerUseCase.createOwner(UserRestMapper.toDomain(createOwnerRequest));

        return ServerResponse.created(userLocation(savedOwner.getId()))
                .body(UserRestMapper.toResponse(savedOwner));
    }

    private static <T> T readBody(ServerRequest request, Class<T> bodyType) throws ServletException, IOException {
        T body = request.body(bodyType);
        if (body == null) {
            throw new HttpMessageNotReadableException(
                    MISSING_BODY_MESSAGE,
                    new ServletServerHttpRequest(request.servletRequest())
            );
        }
        return body;
    }

    private static URI userLocation(Long userId) {
        return UriComponentsBuilder.fromPath(UserRouterRest.USER_BY_ID_PATH)
                .buildAndExpand(userId)
                .toUri();
    }
}
