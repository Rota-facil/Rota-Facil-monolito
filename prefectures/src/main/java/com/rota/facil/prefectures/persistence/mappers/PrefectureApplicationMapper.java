package com.rota.facil.prefectures.persistence.mappers;

import com.rota.facil.prefectures.http.dto.request.prefecture.CreatePrefectureRequest;
import com.rota.facil.prefectures.http.dto.request.prefecture.PrefectureUserRequest;
import com.rota.facil.prefectures.http.dto.request.prefecture.application.CreatePrefectureApplicationRequest;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.CreatePrefectureApplicationResponse;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.PrefectureApplicationResponse;
import com.rota.facil.prefectures.persistence.entitites.PrefectureApplicationEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface PrefectureApplicationMapper {
    PrefectureApplicationEntity map(CreatePrefectureApplicationRequest request);
    CreatePrefectureApplicationResponse mapCreate(PrefectureApplicationEntity entity);
    PrefectureApplicationResponse map(PrefectureApplicationEntity prefectureApplicationFound);

    default CreatePrefectureRequest mapToCreatePrefecture(PrefectureApplicationEntity entity) {
        return new CreatePrefectureRequest(
                entity.getName(),
                entity.getState(),
                entity.getRegion(),
                new PrefectureUserRequest(
                        entity.getResponsibleName(),
                        entity.getResponsibleEmail(),
                        entity.getResponsibleCpf(),
                        "trocar_senha_" + UUID.randomUUID().toString().substring(0, 5)
                )
        );
    }
}
