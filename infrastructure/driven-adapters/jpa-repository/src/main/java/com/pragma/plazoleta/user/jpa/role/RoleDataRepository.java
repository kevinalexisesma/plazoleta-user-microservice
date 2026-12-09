package com.pragma.plazoleta.user.jpa.role;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleDataRepository extends JpaRepository<RoleData, Long> {

    Optional<RoleData> findByName(String name);
}
