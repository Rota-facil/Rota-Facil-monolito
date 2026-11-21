package com.rota.facil.users.persistence.entities;

import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.domain.UserStatus;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.domain.UpdateUserData;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Entity
@Table(name = "users_tb")
//@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserEntity {
    @Id
    @Column(name = "user_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "prefecture_id")
    private PrefectureEntity prefecture;

    private String password;

    private String name;

    private String email;

    @Builder.Default
    private Double score = 5.0;

    private String cpf;

    @Builder.Default
    private Boolean active = true;

    @Builder.Default
    @Column(name = "completed_trips")
    private Long completedTrips = 0L;

    @Builder.Default
    private Long trips = 0L;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private UserStatus status = UserStatus.AVAILABLE;

    @Builder.Default
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public void update(UpdateUserData updateUserData) {
        if (updateUserData.name() != null) this.name = updateUserData.name();
        if (updateUserData.cpf() != null) this.cpf = updateUserData.cpf();
        if (updateUserData.email() != null) this.email = updateUserData.email();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserEntity that)) return false;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    public boolean isDriver() {
        return this.role.equals(Role.DRIVER);
    }

    public boolean isStudent() {
        return this.role.equals(Role.STUDENT);
    }

    public boolean isNotDriver() {
        return !this.isDriver();
    }

    public boolean isNotStudent() {
        return !this.isStudent();
    }

    public void moveToAvailable() {
        if (this.getRole().equals(Role.DRIVER)) this.setStatus(UserStatus.AVAILABLE);
    }

    public void moveToOnRoute() {
        if (this.getRole().equals(Role.DRIVER)) this.setStatus(UserStatus.ON_ROUTE);
    }

    public void increaseTrips() {
        this.trips++;
    }

    public void increaseCompletedTrips() {
        this.completedTrips++;
    }

    public void deactivate() {
        this.active = false;
    }
}
