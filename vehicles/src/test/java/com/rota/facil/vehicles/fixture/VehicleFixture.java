package com.rota.facil.vehicles.fixture;

import java.util.UUID;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.domain.Role;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.domain.VehicleType;
public final class VehicleFixture {
    private VehicleFixture() {}
    public static final UUID PREFECTURE_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    public static UserEntity driver() {
        return UserEntity.builder().id(UUID.randomUUID()).name("Motorista").role(Role.DRIVER)
            .prefecture(PrefectureEntity.builder().id(PREFECTURE_ID).build()).build();
    }
    public static VehicleEntity vehicle() {
        return VehicleEntity.builder().id(UUID.randomUUID()).prefectureId(PREFECTURE_ID)
            .plate("ABC1D23").capacity(40L).vehicleType(VehicleType.BUS).build();
    }
}
