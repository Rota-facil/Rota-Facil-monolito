package com.rota.facil.journey.persistence.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "route_interpretations_tb")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteInterpretationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "route_interpretation_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "route_id", nullable = false)
    private RouteEntity route;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String interpretation;

    @CreationTimestamp
    @Column(nullable = false)
    private LocalDateTime createdAt;
}
