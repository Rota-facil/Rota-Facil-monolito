package com.rota.facil.security.oauth2.controllers;

import org.springframework.http.MediaType;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OAuth2LoginController {

    @GetMapping(
            value = "/oauth2/connect/login",
            produces = MediaType.TEXT_HTML_VALUE
    )
    public String login(CsrfToken csrfToken) {

        return """
                <!DOCTYPE html>
                <html lang="pt-BR">
                <head>
                    <meta charset="UTF-8">
                    <title>Conectar ao Rota Fácil</title>
                </head>
                <body>

                    <h1>Rota Fácil</h1>

                    <h2>Entre na sua conta</h2>

                    <form method="POST"
                          action="/oauth2/connect/login">

                        <input type="hidden"
                               name="%s"
                               value="%s">

                        <label>E-mail</label>
                        <input type="email"
                               name="email"
                               required>

                        <br>

                        <label>Senha</label>
                        <input type="password"
                               name="password"
                               required>

                        <br>

                        <button type="submit">
                            Entrar
                        </button>

                    </form>

                    <p>ou</p>
                    <a href="/oauth2/authorization/google-prefecture">
                        Entrar com Google
                    </a>

                </body>
                </html>
                """.formatted(
                csrfToken.getParameterName(),
                csrfToken.getToken()
        );
    }
}
