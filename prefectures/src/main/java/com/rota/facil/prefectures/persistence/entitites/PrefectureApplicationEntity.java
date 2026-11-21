package com.rota.facil.prefectures.persistence.entitites;

import com.rota.facil.prefectures.domain.BrazilianState;
import com.rota.facil.prefectures.domain.PrefectureValidationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Table(name = "prefecture_applications_tb")
@Entity
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class PrefectureApplicationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "application_id")
    private UUID id;

    @Column(name = "prefecture_name")
    private String name;
    private String municipality;

    @Enumerated(EnumType.STRING)
    private BrazilianState state;

    @Column(name = "ibge_code")
    private String ibgeCode;

    @Column(name = "institutional_email")
    private String institutionalEmail;

    @Column(name = "institutional_phone")
    private String institutionalPhone;

    @Column(name = "responsible_name")
    private String responsibleName;

    @Column(name = "responsible_email")
    private String responsibleEmail;

    @Column(name = "responsible_phone")
    private String responsiblePhone;

    @Column(name = "responsible_cpf")
    private String responsibleCpf;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private PrefectureValidationStatus status = PrefectureValidationStatus.ANALYSIS;

    @Column(name = "privacy_accepted_at")
    private LocalDateTime privacyAcceptedAt;

    @Builder.Default
    @Column(name = "public_access_token")
    private UUID publicAccessToken = UUID.randomUUID();

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Builder.Default
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "reviewed_id")
    private UUID reviewedId;
}
