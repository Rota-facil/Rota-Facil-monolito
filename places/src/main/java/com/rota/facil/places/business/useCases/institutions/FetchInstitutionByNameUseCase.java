package com.rota.facil.places.business.useCases.institutions;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.places.business.helpers.institutions.FindInstitutionByNameHelper;
import com.rota.facil.places.http.dto.response.institutions.InstitutionResponse;
import com.rota.facil.places.persistence.mappers.InstitutionMapper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class FetchInstitutionByNameUseCase {
    private final FindInstitutionByNameHelper findInstitutionByNameHelper;
    private final InstitutionMapper institutionMapper;

    public InstitutionResponse execute(String name, UserEntity currentUser) {
        return institutionMapper.mapToResponse(
                findInstitutionByNameHelper.execute(name, currentUser.getPrefecture().getId())
        );
    }
}
