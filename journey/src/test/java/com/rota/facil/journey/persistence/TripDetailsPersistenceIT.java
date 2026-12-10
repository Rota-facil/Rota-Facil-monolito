package com.rota.facil.journey.persistence;

import com.rota.facil.journey.business.helpers.trips.FindTripByIdAndPrefectureHelper;
import com.rota.facil.journey.business.useCases.trips.fetchTripWithDetailsUseCase;
import com.rota.facil.journey.http.exceptions.TripNotFoundException;
import com.rota.facil.journey.persistence.entities.RouteEntity;
import com.rota.facil.journey.domain.Progress;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.mappers.TripMapper;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.mapstruct.factory.Mappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

/** Run explicitly against a disposable PostGIS database; Hibernate creates and drops its tables. */
@SpringJUnitConfig(TripDetailsPersistenceIT.Config.class)
@EnabledIfEnvironmentVariable(named = "TRIP_TEST_JDBC_URL", matches = ".+")
class TripDetailsPersistenceIT {
    @Autowired TripRepository repository;
    @Autowired fetchTripWithDetailsUseCase fetch;
    @Autowired PlatformTransactionManager transactions;
    @PersistenceContext EntityManager entityManager;
    private UUID tripId;
    private UUID prefectureId;
    private UUID routeId;
    private UUID vehicleId;
    private UserEntity user;

    @BeforeEach void setup() {
        prefectureId = UUID.randomUUID();
        user = UserEntity.builder().prefecture(PrefectureEntity.builder().id(prefectureId).build()).build();
        tripId = new TransactionTemplate(transactions).execute(status -> {
            var route = RouteEntity.builder().name("Rota de teste").prefectureId(prefectureId).build();
            entityManager.persist(route);
            routeId = route.getId();
            var vehicle = VehicleEntity.builder().prefectureId(prefectureId).build();
            entityManager.persist(vehicle);
            vehicleId = vehicle.getId();
            var trip = TripEntity.builder().name("Viagem de teste").prefectureId(prefectureId).route(route).vehicle(vehicle).build();
            entityManager.persist(trip);
            return trip.getId();
        });
    }

    @Test void shouldLoadAndMapDetailsWithoutAnExistingTransactionOrOpenSessionInView() {
        var response = fetch.execute(user, tripId);
        assertEquals(tripId, response.id());
        assertEquals("Rota de teste", response.route().name());
        assertTrue(response.route().institutions().isEmpty());
        assertTrue(response.route().boardPoints().isEmpty());
        assertTrue(response.tripStatus().isEmpty());
        assertEquals(tripId, repository.findTripByIdAndPrefectureId(tripId, prefectureId).orElseThrow().getId());
    }

    @Test void shouldPreservePrefectureIsolation() {
        user.setPrefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build());
        assertThrows(TripNotFoundException.class, () -> fetch.execute(user, tripId));
    }

    @Test void shouldKeepWriteLockRestrictedToAnActiveTransaction() {
        assertThrows(RuntimeException.class, () -> repository.findByIdAndPrefectureIdForUpdate(tripId, prefectureId));
        var result = new TransactionTemplate(transactions).execute(status ->
                repository.findByIdAndPrefectureIdForUpdate(tripId, prefectureId).orElseThrow().getId());
        assertEquals(tripId, result);
    }


    @Test void shouldKeepCancelledTripsVisibleAndAllowAReplacementWithoutLosingHistory() {
        new TransactionTemplate(transactions).executeWithoutResult(status -> {
            var cancelled = entityManager.find(TripEntity.class, tripId);
            cancelled.setActualStatus(Progress.CANCELLED);
            assertFalse(repository.existsNonCancelledTodayByVehicleIdAndRouteIdAndPrefectureId(vehicleId, routeId, prefectureId));
            var secondCancelled = TripEntity.builder().name("Outro cancelamento").route(cancelled.getRoute())
                    .vehicle(cancelled.getVehicle()).prefectureId(prefectureId).actualStatus(Progress.CANCELLED).build();
            entityManager.persist(secondCancelled);
            assertFalse(repository.existsNonCancelledTodayByVehicleIdAndRouteIdAndPrefectureId(vehicleId, routeId, prefectureId));
            var replacement = TripEntity.builder().name("Substituta").route(cancelled.getRoute())
                    .vehicle(cancelled.getVehicle()).prefectureId(prefectureId).build();
            entityManager.persist(replacement);
            assertTrue(repository.existsNonCancelledTodayByVehicleIdAndRouteIdAndPrefectureId(vehicleId, routeId, prefectureId));
            entityManager.flush();
            entityManager.clear();
            var history = repository.findAllTodayByPrefectureId(prefectureId);
            assertEquals(3, history.size());
            assertEquals(2, history.stream().filter(trip -> trip.getActualStatus() == Progress.CANCELLED && trip.isActive()).count());
            var page = repository.findAllPageTodayByPrefectureId(prefectureId, org.springframework.data.domain.PageRequest.of(0, 10));
            assertEquals(3, page.getTotalElements());
            assertEquals(2, page.getContent().stream().filter(trip -> trip.getActualStatus() == Progress.CANCELLED).count());
        });
    }

    @ParameterizedTest @EnumSource(value = Progress.class, names = "CANCELLED", mode = EnumSource.Mode.EXCLUDE)
    void shouldKeepBlockingEveryOtherStatusForTheSameVehicleRouteAndDay(Progress state) {
        new TransactionTemplate(transactions).executeWithoutResult(status -> {
            entityManager.find(TripEntity.class, tripId).setActualStatus(state);
            assertTrue(repository.existsNonCancelledTodayByVehicleIdAndRouteIdAndPrefectureId(vehicleId, routeId, prefectureId));
        });
    }

    @Test void shouldNotTreatOtherVehiclesRoutesPrefecturesDaysOrInactiveRecordsAsDuplicates() {
        assertFalse(repository.existsNonCancelledTodayByVehicleIdAndRouteIdAndPrefectureId(UUID.randomUUID(), routeId, prefectureId));
        assertFalse(repository.existsNonCancelledTodayByVehicleIdAndRouteIdAndPrefectureId(vehicleId, UUID.randomUUID(), prefectureId));
        assertFalse(repository.existsNonCancelledTodayByVehicleIdAndRouteIdAndPrefectureId(vehicleId, routeId, UUID.randomUUID()));
        new TransactionTemplate(transactions).executeWithoutResult(status -> {
            var trip = entityManager.find(TripEntity.class, tripId);
            trip.deactivate();
            assertFalse(repository.existsNonCancelledTodayByVehicleIdAndRouteIdAndPrefectureId(vehicleId, routeId, prefectureId));
            trip.setActive(true);
            entityManager.flush();
            // Creation timestamps are generated by Hibernate; seed the historical date directly in this disposable DB.
            entityManager.createNativeQuery("UPDATE trips_tb SET created_at = CURRENT_DATE - 1 WHERE trip_id = :id")
                    .setParameter("id", tripId).executeUpdate();
            entityManager.clear();
            assertFalse(repository.existsNonCancelledTodayByVehicleIdAndRouteIdAndPrefectureId(vehicleId, routeId, prefectureId));
        });
    }

    @Configuration @EnableTransactionManagement
    @EnableJpaRepositories(basePackageClasses = TripRepository.class,
            includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = TripRepository.class))
    static class Config {
        @Bean DataSource dataSource() {
            return new DriverManagerDataSource(System.getenv("TRIP_TEST_JDBC_URL"), "postgres", "");
        }
        @Bean LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
            var factory = new LocalContainerEntityManagerFactoryBean();
            factory.setDataSource(dataSource);
            factory.setPackagesToScan("com.rota.facil");
            factory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
            factory.setJpaPropertyMap(Map.of("hibernate.hbm2ddl.auto", "create-drop", "hibernate.show_sql", "false"));
            return factory;
        }
        @Bean PlatformTransactionManager transactionManager(EntityManagerFactory factory) { return new JpaTransactionManager(factory); }
        @Bean FindTripByIdAndPrefectureHelper helper(TripRepository repository) { return new FindTripByIdAndPrefectureHelper(repository); }
        @Bean TripMapper mapper() { return Mappers.getMapper(TripMapper.class); }
        @Bean fetchTripWithDetailsUseCase fetch(FindTripByIdAndPrefectureHelper helper, TripMapper mapper) {
            return new fetchTripWithDetailsUseCase(helper, mapper);
        }
    }
}
