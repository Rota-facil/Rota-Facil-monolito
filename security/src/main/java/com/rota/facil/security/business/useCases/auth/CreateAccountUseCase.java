package com.rota.facil.security.business.useCases.auth;

import com.rota.facil.prefectures.business.helpers.FetchPrefectureByIdHelper;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.security.business.helpers.ValidationCreateAccountHelper;
import com.rota.facil.security.persistence.entities.UserTokenEntity;
import com.rota.facil.security.http.dto.request.user.CreateAccountRequest;
import com.rota.facil.security.http.dto.response.token.TokenResponse;
import com.rota.facil.security.service.JWTService;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.messaging.events.internal.UserCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

@UseCase
@RequiredArgsConstructor
public class CreateAccountUseCase {
    private final FetchPrefectureByIdHelper fetchPrefectureByIdHelper;
    private final ValidationCreateAccountHelper validationCreateAccountHelper;
    private final UserRepository userRepository;
    private final JWTService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public TokenResponse execute(CreateAccountRequest request) {
        PrefectureEntity prefecture = this.fetchPrefectureByIdHelper.execute(request.prefectureId());

        this.validationCreateAccountHelper.execute(request.cpf(), request.email());

        UserEntity newUser = UserEntity.builder()
                .cpf(request.cpf())
                .email(request.email())
                .name(request.name())
                .prefecture(prefecture)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.STUDENT)
                .build();

        UserEntity userCreated = this.userRepository.save(newUser);

        this.eventPublisher.publishEvent(new UserCreatedEvent(
                userCreated.getName(),
                userCreated.getEmail(),
                prefecture.getName()
        ));

        UserTokenEntity generatedToken = this.jwtService.generateTokenForNewUser(userCreated);

        return new TokenResponse(generatedToken.getAccessToken(), generatedToken.getRefreshToken());
    }
}
