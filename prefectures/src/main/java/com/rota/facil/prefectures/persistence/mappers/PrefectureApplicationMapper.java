package com.rota.facil.prefectures.persistence.mappers;

import com.rota.facil.prefectures.http.dto.request.prefecture.application.CreatePrefectureApplicationRequest;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.CreatePrefectureApplicationResponse;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.PrefectureApplicationResponse;
import com.rota.facil.prefectures.persistence.entitites.PrefectureApplicationEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface PrefectureApplicationMapper {
    PrefectureApplicationEntity map(CreatePrefectureApplicationRequest request);
    CreatePrefectureApplicationResponse mapCreate(PrefectureApplicationEntity entity);
    PrefectureApplicationResponse map(PrefectureApplicationEntity prefectureApplicationFound);
}
