package com.pragma.plazoleta.user.jpa.role;

import com.pragma.plazoleta.user.jpa.mapper.RoleDataMapper;
import com.pragma.plazoleta.user.model.role.Role;
import com.pragma.plazoleta.user.model.role.gateways.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RoleRepositoryAdapter implements RoleRepository {

    private final RoleDataRepository roleDataRepository;

    @Override
    public Optional<Role> findByName(String name) {
        return roleDataRepository.findByName(name)
                .map(RoleDataMapper::toDomain);
    }
}
