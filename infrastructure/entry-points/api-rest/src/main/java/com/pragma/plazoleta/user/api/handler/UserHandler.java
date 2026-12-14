package com.pragma.plazoleta.user.api.handler;

import com.pragma.plazoleta.user.api.dto.CreateClientRequest;
import com.pragma.plazoleta.user.api.dto.CreateEmployeeRequest;
import com.pragma.plazoleta.user.api.dto.CreateOwnerRequest;
import com.pragma.plazoleta.user.api.error.ApiErrorMessage;
import com.pragma.plazoleta.user.api.mapper.UserRestMapper;
import com.pragma.plazoleta.user.api.router.UserRouterRest;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.usecase.createclient.CreateClientUseCase;
import com.pragma.plazoleta.user.usecase.createemployee.CreateEmployeeUseCase;
import com.pragma.plazoleta.user.usecase.createowner.CreateOwnerUseCase;
import com.pragma.plazoleta.user.usecase.getuserbyid.GetUserByIdUseCase;
import jakarta.servlet.ServletException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;

@Component
@RequiredArgsConstructor
public class UserHandler {

    private final CreateOwnerUseCase createOwnerUseCase;
    private final CreateEmployeeUseCase createEmployeeUseCase;
    private final CreateClientUseCase createClientUseCase;
    private final GetUserByIdUseCase getUserByIdUseCase;
    private final RequestBodyReader requestBodyReader;

    public ServerResponse createOwner(ServerRequest request) throws ServletException, IOException {
        CreateOwnerRequest createOwnerRequest = requestBodyReader.readBody(request, CreateOwnerRequest.class);
        User savedOwner = createOwnerUseCase.createOwner(UserRestMapper.toDomain(createOwnerRequest));

        return ServerResponse.created(userLocation(savedOwner.getId()))
                .body(UserRestMapper.toResponse(savedOwner));
    }

    public ServerResponse createEmployee(ServerRequest request) throws ServletException, IOException {
        Long ownerId = AuthenticatedUserReader.readUserId(request);
        CreateEmployeeRequest createEmployeeRequest = requestBodyReader.readBody(request, CreateEmployeeRequest.class);
        User savedEmployee = createEmployeeUseCase.createEmployee(
                UserRestMapper.toDomain(createEmployeeRequest), ownerId);

        return ServerResponse.created(userLocation(savedEmployee.getId()))
                .body(UserRestMapper.toResponse(savedEmployee));
    }

    public ServerResponse createClient(ServerRequest request) throws ServletException, IOException {
        CreateClientRequest createClientRequest = requestBodyReader.readBody(request, CreateClientRequest.class);
        User savedClient = createClientUseCase.createClient(UserRestMapper.toDomain(createClientRequest));

        return ServerResponse.created(userLocation(savedClient.getId()))
                .body(UserRestMapper.toResponse(savedClient));
    }

    public ServerResponse getUserById(ServerRequest request) {
        User user = getUserByIdUseCase.getUserById(pathId(request));

        return ServerResponse.ok()
                .body(UserRestMapper.toResponse(user));
    }

    private static URI userLocation(Long userId) {
        return UriComponentsBuilder.fromPath(UserRouterRest.USER_BY_ID_PATH)
                .buildAndExpand(userId)
                .toUri();
    }

    private static Long pathId(ServerRequest request) {
        String id = request.pathVariable(UserRouterRest.USER_ID_VARIABLE);
        try {
            return Long.valueOf(id);
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, ApiErrorMessage.INVALID_USER_ID.getMessage(), exception);
        }
    }
}
