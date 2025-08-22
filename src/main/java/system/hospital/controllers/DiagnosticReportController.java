package system.hospital.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.services.DiagnosticReportService;

import java.util.List;

@Tag(name = "Diagnostic Report Management", description = "Operations for creating, updating, retrieving, and deleting diagnostic reports")

@RestController
@RequestMapping("/api/reports")
public class DiagnosticReportController {
    @Autowired
    private DiagnosticReportService diagnosticReportService;

    @Operation(summary = "Create a diagnostic report", description = "Adds a new diagnostic report for a patient")

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<DiagnosticReportResponseDTO>> createReport(@Valid @RequestBody DiagnosticReportDTO dto) {
        DiagnosticReportResponseDTO savedReports = diagnosticReportService.addDiagnosticReport(dto);

        ApiResponse<DiagnosticReportResponseDTO> response = new ApiResponse<>(
                201,
                "Report created successfully",
                savedReports
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Update a diagnostic report", description = "Updates an existing diagnostic report by its ID")

    @PutMapping("/{reportId}/update")
    public ResponseEntity<ApiResponse<DiagnosticReportResponseDTO>> updateReport(@PathVariable int reportId,@Valid @RequestBody DiagnosticReportDTO dto) {
        DiagnosticReportResponseDTO savedReports = diagnosticReportService.updateDiagnosticReport(reportId,dto);

        ApiResponse<DiagnosticReportResponseDTO> response = new ApiResponse<>(
                200,
                "Report updated successfully",
                savedReports
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Get all diagnostic reports", description = "Retrieves all diagnostic reports from the system")

    @GetMapping
    public ResponseEntity<ApiResponse<List<DiagnosticReportResponseDTO>>> getAllReports() {
        List<DiagnosticReportResponseDTO> dtoList = diagnosticReportService.getAllDiagnosticReports();
        return ResponseEntity.ok(new ApiResponse<>(200, "Reports retrieved successfully", dtoList));
    }

    @Operation(summary = "Get reports by lab technician ID", description = "Retrieves all diagnostic reports created by a specific lab technician")

    @GetMapping("/labtech/{labTechId}")
    public ResponseEntity<ApiResponse<List<DiagnosticReportResponseDTO>>> getAllReportsByLabTechId(@PathVariable int labTechId) {
        List<DiagnosticReportResponseDTO> dtoList = diagnosticReportService.getAllDiagnosticReportsByLabTechId(labTechId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Reports for lab technician retrieved successfully", dtoList));
    }

    @Operation(summary = "Get report by patient ID", description = "Retrieves the diagnostic report for a specific patient")

    @GetMapping("/view/{patientId}")
    public ResponseEntity<ApiResponse<DiagnosticReportResponseDTO>> getReportByPatientId(@PathVariable int patientId) {
        DiagnosticReportResponseDTO dtoList = diagnosticReportService.getDiagnosticReportByPatientId(patientId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Report for patient retrieved successfully", dtoList));
    }

    @Operation(summary = "Get report by ID", description = "Retrieves a specific diagnostic report using its ID")

    @GetMapping("/{reportId}")
    public ResponseEntity<ApiResponse<DiagnosticReportResponseDTO>> getReportById(@PathVariable int reportId) {
        DiagnosticReportResponseDTO dto = diagnosticReportService.getDiagnosticReportById(reportId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Report retrieved successfully", dto));
    }

    @Operation(summary = "Delete a diagnostic report", description = "Deletes a diagnostic report using its ID")

    @DeleteMapping("/{reportId}/delete")
    public ResponseEntity<ApiResponse<Void>> deleteReport(@PathVariable int reportId) {
        diagnosticReportService.deleteDiagnosticReport(reportId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Report deleted successfully", null));
    }
}
