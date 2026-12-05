package com.rota.facil.reports.http.controllers;

import com.rota.facil.reports.business.useCases.GenerateCancelledTripsReportUseCase;
import com.rota.facil.reports.business.useCases.GenerateDailyPresenceReportUseCase;
import com.rota.facil.reports.http.dto.ReportDocument;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/transports/reports")
@RequiredArgsConstructor
public class ReportController {
    private final GenerateDailyPresenceReportUseCase dailyPresenceReportUseCase;
    private final GenerateCancelledTripsReportUseCase cancelledTripsReportUseCase;

    @GetMapping("/student-absences")
    public ResponseEntity<ByteArrayResource> dailyPresence(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @AuthenticationPrincipal UserEntity currentUser) {
        return response(dailyPresenceReportUseCase.execute(startDate, endDate, currentUser));
    }

    @GetMapping("/cancelled-trips")
    public ResponseEntity<ByteArrayResource> cancelledTrips(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @AuthenticationPrincipal UserEntity currentUser) {
        return response(cancelledTripsReportUseCase.execute(startDate, endDate, currentUser));
    }

    private ResponseEntity<ByteArrayResource> response(ReportDocument report) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(report.filename()).build().toString())
                .contentLength(report.content().length)
                .body(new ByteArrayResource(report.content()));
    }
}
