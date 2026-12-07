package com.rota.facil.reports.fixture;

import com.rota.facil.journey.domain.Presence;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import java.time.LocalDate;
import java.util.UUID;

public final class ReportFixture {
    private ReportFixture() {}
    public static final LocalDate START = LocalDate.of(2026, 11, 1);
    public static final LocalDate END = START.plusDays(2);
    public static UserEntity user() {
        return UserEntity.builder().id(UUID.randomUUID()).prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build()).build();
    }
    public static TripEntity trip(boolean complete) {
        var trip = TripEntity.builder().name("Viagem A").createdAt(START).build();
        if (complete) {
            trip.setRoute(RouteEntity.builder().name("Rota A").build());
            trip.setVehicle(VehicleEntity.builder().driver(UserEntity.builder().name("Paulo").build()).build());
            trip.setReasonOfCancellation("Manutencao");
        }
        return trip;
    }
    public static TripStatusEntity cancellation(boolean complete) {
        return TripStatusEntity.builder().trip(trip(complete)).createdAt(START.atTime(8, 0)).build();
    }
    public static TripUserEntity presence(boolean complete) {
        var record = TripUserEntity.builder().trip(trip(complete)).presence(Presence.CHECKIN).build();
        if (complete) {
            record.setStudent(UserEntity.builder().name("Ana").build());
            record.setBoardPoint(BoardPointEntity.builder().name("Ponto A").build());
        }
        return record;
    }
}
