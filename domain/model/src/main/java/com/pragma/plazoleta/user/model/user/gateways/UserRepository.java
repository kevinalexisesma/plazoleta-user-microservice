package com.pragma.plazoleta.user.model.user.gateways;

import com.pragma.plazoleta.user.model.user.User;

import java.util.Optional;

public interface UserRepository {

    User save(User user);

    Optional<User> findByEmail(String email);

    boolean existsByIdentityDocument(String identityDocument);

    Optional<User> findById(Long id);
}
