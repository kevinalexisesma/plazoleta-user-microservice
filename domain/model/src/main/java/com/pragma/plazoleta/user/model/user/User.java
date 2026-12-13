package com.pragma.plazoleta.user.model.user;

import com.pragma.plazoleta.user.model.role.Role;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@Builder(toBuilder = true)
public class User {

    private Long id;
    private String name;
    private String lastName;
    private String identityDocument;
    private String cellPhone;
    private LocalDate birthDate;
    private String email;
    private String password;
    private Role role;
    private Long restaurantId;
}
