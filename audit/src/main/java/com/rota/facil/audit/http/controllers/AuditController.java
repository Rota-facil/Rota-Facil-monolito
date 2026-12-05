package com.rota.facil.audit.http.controllers;

import com.rota.facil.audit.business.useCases.ListAuditEventsUseCase;
import com.rota.facil.audit.http.dto.response.AuditEventResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/audit")
public class AuditController {
    private final ListAuditEventsUseCase listAuditEventsUseCase;

    @GetMapping
    public ResponseEntity<Page<AuditEventResponse>> list(
            @AuthenticationPrincipal UserEntity currentUser,
            @ParameterObject @PageableDefault Pageable pageable
    ) {
        return ResponseEntity.ok(listAuditEventsUseCase.execute(currentUser, pageable));
    }
}
