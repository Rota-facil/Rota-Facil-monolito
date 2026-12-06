package com.rota.facil.security.fixture;
import com.rota.facil.security.http.dto.response.token.TokenResponse;
public final class ControllerFixture {
 private ControllerFixture() {}
 public static TokenResponse token(){return new TokenResponse("access-test","refresh-test");}
}
