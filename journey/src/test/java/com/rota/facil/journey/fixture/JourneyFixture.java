package com.rota.facil.journey.fixture;
import com.rota.facil.journey.persistence.entities.*;
import java.util.UUID;
public final class JourneyFixture {
 private JourneyFixture() {}
 public static RouteEntity route() { return RouteEntity.builder().id(UUID.randomUUID()).name("Rota escolar").prefectureId(UUID.randomUUID()).build(); }
 public static TripEntity trip() { return TripEntity.builder().id(UUID.randomUUID()).name("Viagem escolar").prefectureId(UUID.randomUUID()).build(); }
}
