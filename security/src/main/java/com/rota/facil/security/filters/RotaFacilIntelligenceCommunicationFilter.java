package com.rota.facil.security.filters;

import com.rota.facil.security.service.RotaFacilUserDetailsService;
import com.rota.facil.security.user.details.AuthenticatedUser;
import com.rota.facil.users.persistence.entities.UserEntity;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpMethod;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class RotaFacilIntelligenceCommunicationFilter extends OncePerRequestFilter {
    @Value("${x.api.key.intelligence}")
    private String API_KEY_INTELLIGENCE;
    private final static AntPathMatcher ANT_PATH_MATCHER = new AntPathMatcher();

    private final RotaFacilUserDetailsService rotaFacilUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (!API_KEY_INTELLIGENCE.equals(request.getHeader("x-api-key"))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Chave interna inválida");
            return;
        }

        String email = request.getHeader("x-user-email");
        if (email == null || email.isBlank()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Usuário interno não informado");
            return;
        }

        AuthenticatedUser authenticatedUser =
                (AuthenticatedUser) this.rotaFacilUserDetailsService.loadUserByUsername(email);
        Authentication authentication = this.generateAuthentication(authenticatedUser);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        boolean isHeatMapUpload =
                HttpMethod.POST.matches(request.getMethod())
                        && ANT_PATH_MATCHER.match("/files/heat-map/**", path);

        return !isHeatMapUpload;
    }

    private Authentication generateAuthentication(AuthenticatedUser authenticatedUser) {
        return new UsernamePasswordAuthenticationToken(authenticatedUser.getUser(), "", authenticatedUser.getAuthorities());
    }
}
