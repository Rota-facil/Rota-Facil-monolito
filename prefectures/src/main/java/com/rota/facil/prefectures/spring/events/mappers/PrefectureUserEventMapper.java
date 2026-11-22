package com.rota.facil.prefectures.spring.events.mappers;

import com.rota.facil.prefectures.http.dto.request.prefecture.PrefectureUserRequest;
import com.rota.facil.messaging.events.internal.CreateDefaultAdminUserEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface PrefectureUserEventMapper {
    @Mapping(target = "prefectureId", source = "prefectureId")
    @Mapping(target = "prefectureName", source = "prefectureName")
    CreateDefaultAdminUserEvent map(PrefectureUserRequest request, UUID prefectureId, String prefectureName);
}
