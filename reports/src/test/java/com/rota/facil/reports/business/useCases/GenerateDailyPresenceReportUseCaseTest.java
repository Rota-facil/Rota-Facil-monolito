package com.rota.facil.reports.business.useCases;

import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.journey.persistence.entities.TripUserEntity;
import com.rota.facil.journey.persistence.repositories.TripUserRepository;
import com.rota.facil.reports.business.helpers.*;
import com.rota.facil.reports.http.dto.ReportDocument;
import com.rota.facil.reports.fixture.ReportFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenerateDailyPresenceReportUseCaseTest {
    @Mock private TripUserRepository repository;
    @Mock private ReportPdfHelper pdfHelper;
    @Mock private GeneratedReportFileHelper fileHelper;
    @InjectMocks private GenerateDailyPresenceReportUseCase useCase;

    @Test void shouldGenerateReportWithCompleteRecords() {
        assertReport(List.of(ReportFixture.presence(true)), List.of("2026-11-01 | Viagem A | Rota A | Ana | Ponto A | Check-in"), ReportFixture.END);
    }

    @Test void shouldFormatMissingInformation() {
        assertReport(List.of(ReportFixture.presence(false)), List.of("2026-11-01 | Viagem A | Rota não informada | Aluno não informado | Ponto não informado | Check-in"), ReportFixture.END);
    }

    @Test void shouldGenerateEmptyReportForSingleDay() {
        assertReport(List.of(), List.of(), ReportFixture.START);
    }

    @Test void shouldRejectNullStartDate() {
        assertInvalidPeriod(null, ReportFixture.END);
    }

    @Test void shouldRejectNullEndDate() {
        assertInvalidPeriod(ReportFixture.START, null);
    }

    @Test void shouldRejectInvertedPeriod() {
        assertInvalidPeriod(ReportFixture.END, ReportFixture.START);
    }

    private void assertInvalidPeriod(LocalDate start, LocalDate end) {
        var error = assertThrows(IllegalArgumentException.class, () -> useCase.execute(start, end, ReportFixture.user()));
        assertEquals("A data inicial deve ser anterior ou igual à data final", error.getMessage());
        verifyNoInteractions(repository, pdfHelper, fileHelper);
    }

    private void assertReport(List<TripUserEntity> records, List<String> rows, LocalDate end) {
        var start = ReportFixture.START;
        var user = ReportFixture.user();
        byte[] pdf = {1, 2, 3};
        var expected = new ReportDocument(pdf, "presenca-diaria.pdf");
        when(repository.findAllForDailyPresenceReport(user.getPrefecture().getId(), start, end)).thenReturn(records);
        when(pdfHelper.create("Relatório de presença diária", start, end, rows)).thenReturn(pdf);
        when(fileHelper.store(pdf, "presenca-diaria", FileCategory.REPORT_DAILY_PRESENCE, user)).thenReturn(expected);

        var result = useCase.execute(start, end, user);

        assertArrayEquals(pdf, result.content());
        assertEquals(expected.filename(), result.filename());
        verify(repository).findAllForDailyPresenceReport(user.getPrefecture().getId(), start, end);
        verify(pdfHelper).create("Relatório de presença diária", start, end, rows);
        verify(fileHelper).store(pdf, "presenca-diaria", FileCategory.REPORT_DAILY_PRESENCE, user);
    }
}
