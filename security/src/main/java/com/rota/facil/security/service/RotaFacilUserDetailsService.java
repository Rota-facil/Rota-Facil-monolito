package com.rota.facil.security.service;

import com.rota.facil.security.user.details.AuthenticatedUser;
import com.rota.facil.security.http.exceptions.UserNotFoundExceptions;
import com.rota.facil.users.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RotaFacilUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var user = userRepository.findByEmailAndActiveTrue(email)
                .orElseThrow(UserNotFoundExceptions::new);
        // Tenant access is blocked before the asynchronous cascade finishes.
        if (user.getPrefecture() != null && Boolean.FALSE.equals(user.getPrefecture().getActive())) {
            throw new UserNotFoundExceptions();
        }
        return new AuthenticatedUser(user);
    }
}
