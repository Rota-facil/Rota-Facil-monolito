package com.rota.facil.security.http.exceptions;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

public class UserNotFoundExceptions extends UsernameNotFoundException {
    public UserNotFoundExceptions() {
        super("Usuário não foi encontrado");
    }
}
