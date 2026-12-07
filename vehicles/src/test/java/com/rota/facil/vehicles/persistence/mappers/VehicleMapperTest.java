package com.rota.facil.vehicles.persistence.mappers;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static com.rota.facil.vehicles.fixture.VehicleFixture.*;
import com.rota.facil.vehicles.domain.*;
import com.rota.facil.vehicles.http.dto.request.vehicles.*;
import org.mapstruct.factory.Mappers;
class VehicleMapperTest {
 private final VehicleMapper mapper=Mappers.getMapper(VehicleMapper.class);
 @Test void mapsCreateRequest() {
 var request=new CreateVehicleRequest(UUID.randomUUID(),40L,"ABC1D23",VehicleType.BUS);
 var result=mapper.map(request);
 assertEquals(request.capacity(),result.getCapacity()); assertEquals(request.plate(),result.getPlate());
 assertEquals(request.vehicleType(),result.getVehicleType());
 }
 @Test void mapsUpdateRequest() {
 var user=driver(); var request=new UpdateVehicleRequest(user.getId(),42L,"DEF1G23",VehicleStatus.OPERATION);
 var result=mapper.map(request,user);
 assertEquals(request.capacity(),result.capacity()); assertEquals(request.plate(),result.plate());
 assertEquals(request.status(),result.status()); assertSame(user,result.driver());
 }
 @Test void mapsCreateResponse() {
 var entity=vehicle(); entity.setDriver(driver());
 var result=mapper.map(entity);
 assertEquals(entity.getId(),result.id()); assertEquals(entity.getPlate(),result.plate());
 assertEquals(entity.getCapacity(),result.capacity()); assertEquals(entity.getPrefectureId(),result.prefectureId());
 assertEquals(entity.getStatus(),result.status()); assertEquals(entity.getVehicleType(),result.vehicleType());
 assertEquals(entity.isActive(),result.active()); assertEquals(entity.getDriver().getId(),result.driver().id());
 assertEquals(entity.getDriver().getName(),result.driver().name());
 }
 @Test void mapsFetchResponse() {
 var entity=vehicle(); entity.setDriver(driver());
 var result=mapper.mapToFetchResponse(entity);
 assertEquals(entity.getId(),result.id()); assertEquals(entity.getPlate(),result.plate());
 assertEquals(entity.getCapacity(),result.capacity()); assertEquals(entity.getPrefectureId(),result.prefectureId());
 assertEquals(entity.getStatus(),result.status()); assertEquals(entity.getVehicleType(),result.vehicleType());
 assertEquals(entity.isActive(),result.active()); assertEquals(entity.getDriver().getId(),result.driver().id());
 assertEquals(entity.getDriver().getName(),result.driver().name());
 }
 @Test void mapsListResponse() {
 var entity=vehicle(); entity.setDriver(driver());
 var result=mapper.mapToListResponse(entity);
 assertEquals(entity.getId(),result.id()); assertEquals(entity.getPlate(),result.plate());
 assertEquals(entity.getCapacity(),result.capacity()); assertEquals(entity.getPrefectureId(),result.prefectureId());
 assertEquals(entity.getStatus(),result.status()); assertEquals(entity.getVehicleType(),result.vehicleType());
 assertEquals(entity.isActive(),result.active()); assertEquals(entity.getDriver().getId(),result.driver().id());
 assertEquals(entity.getDriver().getName(),result.driver().name());
 }
 @Test void mapsUpdateResponse() {
 var entity=vehicle(); entity.setDriver(driver());
 var result=mapper.mapToUpdateResponse(entity);
 assertEquals(entity.getId(),result.id()); assertEquals(entity.getPlate(),result.plate());
 assertEquals(entity.getCapacity(),result.capacity()); assertEquals(entity.getPrefectureId(),result.prefectureId());
 assertEquals(entity.getStatus(),result.status()); assertEquals(entity.getVehicleType(),result.vehicleType());
 assertEquals(entity.isActive(),result.active()); assertEquals(entity.getDriver().getId(),result.driver().id());
 assertEquals(entity.getDriver().getName(),result.driver().name());
 }
 @Test void mapsVehicleResponse() {
 var entity=vehicle(); entity.setDriver(driver());
 var result=mapper.mapResponse(entity);
 assertEquals(entity.getId(),result.id()); assertEquals(entity.getPlate(),result.plate());
 assertEquals(entity.getCapacity(),result.capacity()); assertEquals(entity.getPrefectureId(),result.prefectureId());
 assertEquals(entity.getStatus(),result.status()); assertEquals(entity.getVehicleType(),result.vehicleType());
 assertEquals(entity.isActive(),result.active()); assertEquals(entity.getDriver().getId(),result.driver().id());
 assertEquals(entity.getDriver().getName(),result.driver().name());
 }
}
