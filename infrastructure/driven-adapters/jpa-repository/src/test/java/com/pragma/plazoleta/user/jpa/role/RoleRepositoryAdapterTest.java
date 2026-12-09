package com.pragma.plazoleta.user.jpa.role;

import com.pragma.plazoleta.user.model.role.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleRepositoryAdapterTest {

    private static final String OWNER_ROLE_NAME = "OWNER";

    @Mock
    private RoleDataRepository roleDataRepository;

    @InjectMocks
    private RoleRepositoryAdapter roleRepositoryAdapter;

    @Test
    void shouldReturnMappedRoleWhenNameExists() {
        RoleData ownerRoleData = RoleData.builder()
                .id(2L)
                .name(OWNER_ROLE_NAME)
                .description("Propietario de restaurante")
                .build();
        when(roleDataRepository.findByName(OWNER_ROLE_NAME)).thenReturn(Optional.of(ownerRoleData));

        Optional<Role> role = roleRepositoryAdapter.findByName(OWNER_ROLE_NAME);

        assertThat(role).get().usingRecursiveComparison().isEqualTo(ownerRoleData);
    }

    @Test
    void shouldReturnEmptyWhenNameDoesNotExist() {
        when(roleDataRepository.findByName(OWNER_ROLE_NAME)).thenReturn(Optional.empty());

        Optional<Role> role = roleRepositoryAdapter.findByName(OWNER_ROLE_NAME);

        assertThat(role).isEmpty();
    }
}
