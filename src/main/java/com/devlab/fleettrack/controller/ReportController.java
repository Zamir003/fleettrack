package com.devlab.fleettrack.controller;

import com.devlab.fleettrack.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
@PreAuthorize("hasAnyRole('ADMIN', 'FLEET_MANAGER')")
@Tag(name = "Reports", description = "Downloadable PDF reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/fleet")
    @Operation(summary = "Download the fleet status report")
    @ApiResponse(responseCode = "200", description = "PDF file",
            content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE,
                    schema = @Schema(type = "string", format = "binary")))
    public ResponseEntity<byte[]> downloadFleetReport() {
        return pdf("fleet-report.pdf", reportService.createFleetReport());
    }

    @GetMapping("/vehicles/{id}/maintenance")
    @Operation(summary = "Download the maintenance history report of a vehicle")
    @ApiResponse(responseCode = "200", description = "PDF file",
            content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE,
                    schema = @Schema(type = "string", format = "binary")))
    @ApiResponse(responseCode = "404", description = "Vehicle not found", content = @Content)
    public ResponseEntity<byte[]> downloadMaintenanceReport(@PathVariable Long id) {
        return pdf("maintenance-report-vehicle-%d.pdf".formatted(id), reportService.createMaintenanceReport(id));
    }

    @GetMapping("/drivers")
    @Operation(summary = "Download the driver report with currently assigned vehicles")
    @ApiResponse(responseCode = "200", description = "PDF file",
            content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE,
                    schema = @Schema(type = "string", format = "binary")))
    public ResponseEntity<byte[]> downloadDriverReport() {
        return pdf("driver-report.pdf", reportService.createDriverReport());
    }

    // attachment: brauzer faylı ekranda açmır, endirir
    private ResponseEntity<byte[]> pdf(String fileName, byte[] content) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(fileName).build().toString())
                .body(content);
    }
}
