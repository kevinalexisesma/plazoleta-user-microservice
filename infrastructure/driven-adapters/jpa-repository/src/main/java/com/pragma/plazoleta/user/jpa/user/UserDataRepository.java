package com.pragma.plazoleta.user.jpa.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserDataRepository extends JpaRepository<UserData, Long> {

    Optional<UserData> findByEmail(String email);

    boolean existsByIdentityDocument(String identityDocument);
}
