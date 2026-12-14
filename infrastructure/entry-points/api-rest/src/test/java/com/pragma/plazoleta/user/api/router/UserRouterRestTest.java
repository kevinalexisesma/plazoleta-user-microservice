package com.pragma.plazoleta.user.api.router;

import com.pragma.plazoleta.user.api.error.GlobalErrorHandler;
import com.pragma.plazoleta.user.api.handler.RequestBodyReader;
import com.pragma.plazoleta.user.api.handler.UserHandler;
import com.pragma.plazoleta.user.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.user.model.exception.DomainValidationException;
import com.pragma.plazoleta.user.model.exception.MissingConfigurationException;
import com.pragma.plazoleta.user.model.exception.NotFoundException;
import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.usecase.createclient.CreateClientUseCase;
import com.pragma.plazoleta.user.usecase.createemployee.CreateEmployeeUseCase;
import com.pragma.plazoleta.user.usecase.createowner.CreateOwnerUseCase;
import com.pragma.plazoleta.user.usecase.getuserbyid.GetUserByIdUseCase;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserRouterRestTest {

    private static final String OWNER_JSON = """
            {
              "name": "Ana",
              "lastName": "Diaz",
              "identityDocument": "1090123456",
              "cellPhone": "+573005698325",
              "birthDate": "1995-04-10",
              "email": "ana.diaz@mail.com",
              "password": "secret123"
            }
            """;
    private static final String UNEXPECTED_ERROR_DETAIL = "An unexpected error occurred";

    @Mock
    private CreateOwnerUseCase createOwnerUseCase;

    @Mock
    private CreateEmployeeUseCase createEmployeeUseCase;

    @Mock
    private CreateClientUseCase createClientUseCase;

    @Mock
    private GetUserByIdUseCase getUserByIdUseCase;

    @Captor
    private ArgumentCaptor<User> ownerCaptor;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        RequestBodyReader requestBodyReader = new RequestBodyReader(
                Validation.buildDefaultValidatorFactory().getValidator());
        UserHandler userHandler = new UserHandler(
                createOwnerUseCase, createEmployeeUseCase, createClientUseCase, getUserByIdUseCase, requestBodyReader);
        UserRouterRest userRouterRest = new UserRouterRest();
        mockMvc = MockMvcBuilders
                .routerFunctions(userRouterRest.userRoutes(userHandler, new GlobalErrorHandler()))
                .build();
    }

    private static User savedOwner() {
        return User.builder()
                .id(1L)
                .name("Ana")
                .lastName("Diaz")
                .identityDocument("1090123456")
                .cellPhone("+573005698325")
                .birthDate(LocalDate.of(1995, 4, 10))
                .email("ana.diaz@mail.com")
                .password("$2a$10$hashedSecret")
                .role(Role.OWNER)
                .build();
    }

    private static Stream<Arguments> domainErrorsAndExpectedResponse() {
        return Stream.of(
                Arguments.of(new DomainValidationException("name is required"), 400, "name is required"),
                Arguments.of(new AlreadyExistsException("This email is already registered"), 409,
                        "This email is already registered"),
                Arguments.of(new NotFoundException("User not found"), 404, "User not found"),
                Arguments.of(new MissingConfigurationException("Role OWNER is not configured"), 500,
                        UNEXPECTED_ERROR_DETAIL),
                Arguments.of(new IllegalStateException("Database is down"), 500, UNEXPECTED_ERROR_DETAIL)
        );
    }

    @Test
    void shouldCreateOwnerAndReturnCreatedWithLocationAndWithoutPassword() throws Exception {
        when(createOwnerUseCase.createOwner(any(User.class))).thenReturn(savedOwner());

        mockMvc.perform(post(UserRouterRest.OWNERS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(OWNER_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/users/1"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ana"))
                .andExpect(jsonPath("$.lastName").value("Diaz"))
                .andExpect(jsonPath("$.identityDocument").value("1090123456"))
                .andExpect(jsonPath("$.cellPhone").value("+573005698325"))
                .andExpect(jsonPath("$.birthDate").value("1995-04-10"))
                .andExpect(jsonPath("$.email").value("ana.diaz@mail.com"))
                .andExpect(jsonPath("$.role").value("OWNER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void shouldSendRequestDataToUseCaseWithoutIdAndRole() throws Exception {
        when(createOwnerUseCase.createOwner(any(User.class))).thenReturn(savedOwner());

        mockMvc.perform(post(UserRouterRest.OWNERS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(OWNER_JSON));

        verify(createOwnerUseCase).createOwner(ownerCaptor.capture());
        User sentOwner = ownerCaptor.getValue();
        assertThat(sentOwner.getId()).isNull();
        assertThat(sentOwner.getRole()).isNull();
        assertThat(sentOwner.getEmail()).isEqualTo("ana.diaz@mail.com");
        assertThat(sentOwner.getPassword()).isEqualTo("secret123");
        assertThat(sentOwner.getBirthDate()).isEqualTo(LocalDate.of(1995, 4, 10));
    }

    @ParameterizedTest
    @MethodSource("domainErrorsAndExpectedResponse")
    void shouldTranslateErrorToProblemDetail(RuntimeException error, int expectedStatus, String expectedDetail)
            throws Exception {
        when(createOwnerUseCase.createOwner(any(User.class))).thenThrow(error);

        mockMvc.perform(post(UserRouterRest.OWNERS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(OWNER_JSON))
                .andExpect(status().is(expectedStatus))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(expectedStatus))
                .andExpect(jsonPath("$.detail").value(expectedDetail))
                .andExpect(jsonPath("$.instance").value(UserRouterRest.OWNERS_PATH));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{ \"name\": ", "{ \"birthDate\": \"1995-13-40\" }", "[]", "null"})
    void shouldReturnBadRequestWhenBodyIsMalformed(String malformedBody) throws Exception {
        mockMvc.perform(post(UserRouterRest.OWNERS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedBody))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Malformed request body"));

        verifyNoInteractions(createOwnerUseCase);
    }

    @Test
    void shouldReturnUnsupportedMediaTypeWhenBodyIsNotJson() throws Exception {
        mockMvc.perform(post(UserRouterRest.OWNERS_PATH)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("name=Ana"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(415));

        verifyNoInteractions(createOwnerUseCase);
    }

    @Test
    void shouldReturnUserWithoutPasswordWhenIdExists() throws Exception {
        when(getUserByIdUseCase.getUserById(1L)).thenReturn(savedOwner());

        mockMvc.perform(get(UserRouterRest.USER_BY_ID_PATH, 1))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ana"))
                .andExpect(jsonPath("$.email").value("ana.diaz@mail.com"))
                .andExpect(jsonPath("$.role").value("OWNER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        when(getUserByIdUseCase.getUserById(99L)).thenThrow(new NotFoundException("User 99 not found"));

        mockMvc.perform(get(UserRouterRest.USER_BY_ID_PATH, 99))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("User 99 not found"))
                .andExpect(jsonPath("$.instance").value("/api/v1/users/99"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "1.5", "99999999999999999999"})
    void shouldReturnBadRequestWhenIdIsNotANumber(String invalidId) throws Exception {
        mockMvc.perform(get(UserRouterRest.USER_BY_ID_PATH, invalidId))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("The user id must be a number"));

        verifyNoInteractions(getUserByIdUseCase);
    }
}
