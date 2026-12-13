package com.pragma.plazoleta.user.model.security.gateways;

import com.pragma.plazoleta.user.model.user.User;

public interface TokenGenerator {

    String generate(User user);
}
