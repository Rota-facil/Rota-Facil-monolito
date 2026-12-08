package com.rota.facil.security.oauth2.controllers;

import org.springframework.http.MediaType;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OAuth2LoginController {

    @GetMapping(
            value = "/oauth2/connect/login",
            produces = MediaType.TEXT_HTML_VALUE
    )
    public String login(
            CsrfToken csrfToken,
            @RequestParam(name = "error", required = false) String error,
            @RequestParam(name = "expired", required = false) String expired,
            @RequestParam(name = "ineligible", required = false) String ineligible
    ) {
        String feedback = "";
        if (error != null) {
            feedback = "<p role=\"alert\">Não foi possível entrar. Confira o e-mail e a senha da sua conta do Rota Fácil.</p>";
        } else if (ineligible != null) {
            feedback = "<p role=\"alert\">Entre com uma conta vinculada a uma prefeitura para conectar ao ChatGPT.</p>";
        } else if (expired != null) {
            feedback = "<p role=\"alert\">Abra a conexão novamente no ChatGPT para continuar.</p>";
        }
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

                    %s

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
                feedback,
                csrfToken.getParameterName(),
                csrfToken.getToken()
        );
    }
}
