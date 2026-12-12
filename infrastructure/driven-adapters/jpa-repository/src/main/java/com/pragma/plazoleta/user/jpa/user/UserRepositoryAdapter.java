package com.pragma.plazoleta.user.jpa.user;

import com.pragma.plazoleta.user.jpa.mapper.UserDataMapper;
import com.pragma.plazoleta.user.model.exception.AlreadyExistsException;
import com.pragma.plazoleta.user.model.exception.ErrorMessage;
import com.pragma.plazoleta.user.model.user.User;
import com.pragma.plazoleta.user.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {

    private static final String EMAIL_UNIQUE_CONSTRAINT = "uk_usuarios_correo";
    private static final String IDENTITY_DOCUMENT_UNIQUE_CONSTRAINT = "uk_usuarios_numero_documento";

    private final UserDataRepository userDataRepository;

    @Override
    public User save(User user) {
        try {
            UserData savedUser = userDataRepository.save(UserDataMapper.toData(user));
            return UserDataMapper.toDomain(savedUser);
        } catch (DataIntegrityViolationException exception) {
            if (isUniqueViolation(exception, EMAIL_UNIQUE_CONSTRAINT)) {
                throw new AlreadyExistsException(ErrorMessage.EMAIL_ALREADY_EXISTS.format(), exception);
            }
            if (isUniqueViolation(exception, IDENTITY_DOCUMENT_UNIQUE_CONSTRAINT)) {
                throw new AlreadyExistsException(ErrorMessage.IDENTITY_DOCUMENT_ALREADY_EXISTS.format(), exception);
            }
            throw exception;
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userDataRepository.findByEmail(email)
                .map(UserDataMapper::toDomain);
    }

    @Override
    public boolean existsByIdentityDocument(String identityDocument) {
        return userDataRepository.existsByIdentityDocument(identityDocument);
    }

    @Override
    public Optional<User> findById(Long id) {
        return userDataRepository.findById(id)
                .map(UserDataMapper::toDomain);
    }

    private boolean isUniqueViolation(DataIntegrityViolationException exception, String constraintName) {
        String detail = exception.getMostSpecificCause().getMessage();
        return detail != null && detail.contains(constraintName);
    }
}
