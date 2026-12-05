package com.rota.facil.reports.business.useCases;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.journey.persistence.entities.TripUserEntity;
import com.rota.facil.journey.persistence.repositories.TripUserRepository;
import com.rota.facil.reports.business.helpers.GeneratedReportFileHelper;
import com.rota.facil.reports.business.helpers.ReportPdfHelper;
import com.rota.facil.reports.http.dto.ReportDocument;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@UseCase
@RequiredArgsConstructor
public class GenerateDailyPresenceReportUseCase {
    private final TripUserRepository tripUserRepository;
    private final ReportPdfHelper reportPdfHelper;
    private final GeneratedReportFileHelper generatedReportFileHelper;

    @Transactional
    public ReportDocument execute(LocalDate startDate, LocalDate endDate, UserEntity currentUser) {
        validatePeriod(startDate, endDate);
        List<TripUserEntity> records = tripUserRepository.findAllForDailyPresenceReport(
                currentUser.getPrefecture().getId(), startDate, endDate);
        List<String> rows = records.stream().map(this::format).toList();
        byte[] pdf = reportPdfHelper.create("Relatório de presença diária", startDate, endDate, rows);
        return generatedReportFileHelper.store(pdf, "presenca-diaria", FileCategory.REPORT_DAILY_PRESENCE, currentUser);
    }

    private String format(TripUserEntity record) {
        var trip = record.getTrip();
        String student = record.getStudent() == null ? "Aluno não informado" : record.getStudent().getName();
        String route = trip.getRoute() == null ? "Rota não informada" : trip.getRoute().getName();
        String point = record.getBoardPoint() == null ? "Ponto não informado" : record.getBoardPoint().getName();
        return String.format("%s | %s | %s | %s | %s | %s", trip.getCreatedAt(), trip.getName(), route,
                student, point, record.getPresence().getDescription());
    }

    private void validatePeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("A data inicial deve ser anterior ou igual à data final");
        }
    }
}
