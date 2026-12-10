package com.pragma.plazoleta.user.usecase.getuserbyid;

import com.pragma.plazoleta.user.model.exception.NotFoundException;
import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.model.user.gateways.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetUserByIdUseCaseTest {

    private static final Long USER_ID = 7L;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private GetUserByIdUseCase getUserByIdUseCase;

    @Test
    void shouldReturnUserFoundByRepository() {
        User storedUser = User.builder()
                .id(USER_ID)
                .name("Ana")
                .role(Role.builder().id(2L).name("OWNER").build())
                .build();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(storedUser));

        User result = getUserByIdUseCase.getUserById(USER_ID);

        assertThat(result).isSameAs(storedUser);
    }

    @Test
    void shouldThrowNotFoundWhenUserDoesNotExist() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getUserByIdUseCase.getUserById(USER_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("User 7 not found");
    }
}
