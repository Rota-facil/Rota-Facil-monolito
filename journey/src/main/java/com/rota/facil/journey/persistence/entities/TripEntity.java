package com.rota.facil.journey.persistence.entities;

import com.rota.facil.journey.domain.Delay;
import com.rota.facil.journey.domain.Progress;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Table(name = "trips_tb")
@Builder
@Entity
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class TripEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "trip_id")
    private UUID id;

    private String name;

    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private VehicleEntity vehicle;

    @Builder.Default
    private Long students = 0L;

    @ManyToOne
    @JoinColumn(name = "route_id")
    private RouteEntity route;

    @Column(name = "reason_of_cancellation")
    private String reasonOfCancellation;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "actual_status")
    private Progress actualStatus = Progress.NOT_STARTED;

    @Builder.Default
    private Double latitude = 0.0;

    @Builder.Default
    private Double longitude = 0.0;

    @Column(name = "prefecture_id")
    private UUID prefectureId;

    @Column(columnDefinition = "geography(Point,4326)")
    private Point geom;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "path_", columnDefinition = "jsonb")
    private double[][] path;

    @Column(name = "distance_travel_estimated")
    private double distanceTravelEstimated;

    @Column(name = "duration_estimated")
    private double durationEstimated;

    @Column(name = "way_point_sequence")
    private String wayPointSequence;

    @Builder.Default
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDate createdAt = LocalDate.now();

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL)
    private List<TripStatusEntity> tripStatus;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL)
    private List<InstitutionVisitedEntity> institutionsVisited;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL)
    private List<BoardPointVisitedEntity> boardPointsVisited;

    @ManyToMany
    @JoinTable(
            name = "ignored_institutions_tb",
            joinColumns = @JoinColumn(name = "trip_id"),
            inverseJoinColumns = @JoinColumn(name = "institution_id")
    )
    private List<InstitutionEntity> ignoredInstitutions;

    @ManyToMany
    @JoinTable(
            name = "ignored_board_points_tb",
            joinColumns = @JoinColumn(name = "trip_id"),
            inverseJoinColumns = @JoinColumn(name = "board_point_id")
    )
    private List<BoardPointEntity> ignoredBoardPoints;

    @Builder.Default
    private boolean active = true;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TripEntity that)) return false;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    public void increaseStudents() {
        this.students++;
    }

    public void decreaseStudents() {
        this.students--;
    }

    public void updateCoordinates(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.geom = new GeometryFactory(new PrecisionModel(), 4326).createPoint(new Coordinate(latitude, longitude));
    }

    public void addNewStatus(Progress progress, Delay delay) {
        if (this.tripStatus == null) this.tripStatus = new ArrayList<>();

        this.tripStatus.add(
                TripStatusEntity.builder()
                        .trip(this)
                        .delay(delay)
                        .progress(progress)
                        .description(progress.getTitle())
                        .build()
        );

        this.actualStatus = progress;
    }

    public void addNewStatus(Progress progress, String name, Delay delay) {
        if (this.tripStatus == null) this.tripStatus = new ArrayList<>();

        this.tripStatus.add(
                TripStatusEntity.builder()
                        .trip(this)
                        .delay(delay)
                        .progress(progress)
                        .description(progress + name)
                        .build()
        );
    }

    public void deactivate() {
        this.active = false;
    }
}
