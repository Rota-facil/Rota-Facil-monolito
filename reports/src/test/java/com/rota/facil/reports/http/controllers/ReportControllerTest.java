package com.rota.facil.reports.http.controllers;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.reports.business.useCases.*;
import com.rota.facil.reports.http.dto.ReportDocument;
import com.rota.facil.reports.fixture.ReportFixture;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class ReportControllerTest {
    @Mock GenerateDailyPresenceReportUseCase daily;
    @Mock GenerateCancelledTripsReportUseCase cancelled;
    @InjectMocks ReportController controller;
    @Test void shouldReturnDailyPresencePdf() {
        var user = ReportFixture.user();
        var document = new ReportDocument(new byte[]{1, 2}, "presence.pdf");
        when(daily.execute(ReportFixture.START, ReportFixture.END, user)).thenReturn(document);
        assertResponse(document, controller.dailyPresence(ReportFixture.START, ReportFixture.END, user));
        verify(daily).execute(ReportFixture.START, ReportFixture.END, user);
        verifyNoInteractions(cancelled);
    }
    @Test void shouldReturnCancelledTripsPdf() {
        var user = ReportFixture.user();
        var document = new ReportDocument(new byte[]{3, 4}, "cancelled.pdf");
        when(cancelled.execute(ReportFixture.START, ReportFixture.END, user)).thenReturn(document);
        assertResponse(document, controller.cancelledTrips(ReportFixture.START, ReportFixture.END, user));
        verify(cancelled).execute(ReportFixture.START, ReportFixture.END, user);
        verifyNoInteractions(daily);
    }
    @Test void shouldPropagateUseCaseFailure() {
        var user = ReportFixture.user();
        var failure = new IllegalArgumentException("invalid period");
        when(daily.execute(ReportFixture.END, ReportFixture.START, user)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalArgumentException.class,
                () -> controller.dailyPresence(ReportFixture.END, ReportFixture.START, user)));
        verifyNoInteractions(cancelled);
    }
    private void assertResponse(ReportDocument document, ResponseEntity<ByteArrayResource> response) {
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.APPLICATION_PDF, response.getHeaders().getContentType());
        assertEquals(document.filename(), response.getHeaders().getContentDisposition().getFilename());
        assertEquals("attachment", response.getHeaders().getContentDisposition().getType());
        assertEquals(document.content().length, response.getHeaders().getContentLength());
        assertArrayEquals(document.content(), response.getBody().getByteArray());
    }
}
