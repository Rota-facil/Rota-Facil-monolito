package com.rota.facil.security.business.helpers;

import com.rota.facil.security.user.details.AuthenticatedUser;
import com.rota.facil.users.persistence.entities.UserEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class FetchAuthenticatedUserPropertiesHelper {
    public UserEntity execute()  {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();


        if (authentication == null || authentication.getPrincipal() == null || !authentication.isAuthenticated()) throw new RuntimeException("Usuário não autenticado");

        UserEntity authenticatedUser = (UserEntity) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();


        if (authenticatedUser == null) throw new RuntimeException("Usuário não autenticado");

        return authenticatedUser;
    }
}
