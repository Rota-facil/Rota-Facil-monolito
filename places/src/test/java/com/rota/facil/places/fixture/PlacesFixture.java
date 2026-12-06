package com.rota.facil.places.fixture;
import java.util.UUID;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.places.persistence.entitites.*;
import com.rota.facil.places.http.dto.response.boardpoints.*;
import com.rota.facil.places.http.dto.response.institutions.*;
public final class PlacesFixture {
 private PlacesFixture() {}
 public static UserEntity user(UUID prefectureId) {
  return UserEntity.builder().id(UUID.randomUUID()).prefecture(PrefectureEntity.builder().id(prefectureId).build()).build();
 }
 public static BoardPointEntity boardPoint(UUID prefectureId) {
  return BoardPointEntity.builder().id(UUID.randomUUID()).prefectureId(prefectureId).name("Local teste").latitude(-6.1).longitude(-38.2).build();
 }
 public static BoardPointResponse response(BoardPointEntity e) {
  return new BoardPointResponse(e.getId(),e.getPrefectureId(),e.getName(),e.getLatitude(),e.getLongitude(),e.getCreatedAt());
 }
 public static InstitutionEntity institution(UUID prefectureId) {
  return InstitutionEntity.builder().id(UUID.randomUUID()).prefectureId(prefectureId).name("Local teste").latitude(-6.1).longitude(-38.2).build();
 }
 public static InstitutionResponse response(InstitutionEntity e) {
  return new InstitutionResponse(e.getId(),e.getPrefectureId(),e.getName(),e.getLatitude(),e.getLongitude(),e.getCreatedAt());
 }
}
