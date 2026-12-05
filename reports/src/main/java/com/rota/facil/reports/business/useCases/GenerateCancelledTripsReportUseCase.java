package com.rota.facil.reports.business.useCases;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.journey.persistence.entities.TripStatusEntity;
import com.rota.facil.journey.persistence.repositories.TripStatusRepository;
import com.rota.facil.reports.business.helpers.GeneratedReportFileHelper;
import com.rota.facil.reports.business.helpers.ReportPdfHelper;
import com.rota.facil.reports.http.dto.ReportDocument;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@UseCase
@RequiredArgsConstructor
public class GenerateCancelledTripsReportUseCase {
    private final TripStatusRepository tripStatusRepository;
    private final ReportPdfHelper reportPdfHelper;
    private final GeneratedReportFileHelper generatedReportFileHelper;

    @Transactional
    public ReportDocument execute(LocalDate startDate, LocalDate endDate, UserEntity currentUser) {
        validatePeriod(startDate, endDate);
        List<TripStatusEntity> records = tripStatusRepository.findCancelledTripsForReport(
                currentUser.getPrefecture().getId(), startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        List<String> rows = records.stream().map(this::format).toList();
        byte[] pdf = reportPdfHelper.create("Relatório de viagens canceladas", startDate, endDate, rows);
        return generatedReportFileHelper.store(pdf, "viagens-canceladas", FileCategory.REPORT_CANCELLED_TRIPS, currentUser);
    }

    private String format(TripStatusEntity record) {
        var trip = record.getTrip();
        String route = trip.getRoute() == null ? "Rota não informada" : trip.getRoute().getName();
        String driver = trip.getVehicle() == null || trip.getVehicle().getDriver() == null
                ? "Motorista não informado" : trip.getVehicle().getDriver().getName();
        return String.format("%s | %s | %s | %s | %s", record.getCreatedAt(), trip.getName(), route,
                driver, trip.getReasonOfCancellation() == null ? "Motivo não informado" : trip.getReasonOfCancellation());
    }

    private void validatePeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("A data inicial deve ser anterior ou igual à data final");
        }
    }
}
