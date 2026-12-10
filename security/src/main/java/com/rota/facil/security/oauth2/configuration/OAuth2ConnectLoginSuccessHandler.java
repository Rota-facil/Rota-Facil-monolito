package com.rota.facil.security.oauth2.configuration;

import com.rota.facil.security.user.details.AuthenticatedUser;
import com.rota.facil.users.domain.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import java.io.IOException;

public class OAuth2ConnectLoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {
    private final HttpSessionSecurityContextRepository sessions = new HttpSessionSecurityContextRepository();

    public OAuth2ConnectLoginSuccessHandler() {
        setDefaultTargetUrl("/oauth2/connect/login?expired");
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        var context = SecurityContextHolder.createEmptyContext();
        if (!(authentication.getPrincipal() instanceof AuthenticatedUser account)
                || account.getUser().getId() == null
                || account.getUser().getPrefecture() == null
                || account.getUser().getPrefecture().getId() == null
                || !Boolean.TRUE.equals(account.getUser().getActive())
                || !Boolean.TRUE.equals(account.getUser().getPrefecture().getActive())
                || (account.getUser().getRole() != Role.ADMIN && account.getUser().getRole() != Role.SUPERUSER)) {
            SecurityContextHolder.setContext(context);
            sessions.saveContext(context, request, response);
            getRedirectStrategy().sendRedirect(request, response, "/oauth2/connect/login?ineligible");
            return;
        }

        // The authorization service persists the session principal as part of consent.
        var manager = account.getUser();
        var oauthAuthentication = UsernamePasswordAuthenticationToken.authenticated(
                manager.getId().toString(), null, authentication.getAuthorities());
        oauthAuthentication.setDetails(manager.getPrefecture().getId().toString());
        context.setAuthentication(oauthAuthentication);
        SecurityContextHolder.setContext(context);
        sessions.saveContext(context, request, response);
        super.onAuthenticationSuccess(request, response, oauthAuthentication);
    }
}
