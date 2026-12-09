package com.pragma.plazoleta.user.model.role.gateways;

import com.pragma.plazoleta.user.model.role.Role;

import java.util.Optional;

public interface RoleRepository {

    Optional<Role> findByName(String name);
}
