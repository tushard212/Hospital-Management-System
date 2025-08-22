package system.hospital.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.services.DiagnosticReportService;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class DiagnosticReportController {
    @Autowired
    private DiagnosticReportService diagnosticReportService;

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

    @GetMapping
    public ResponseEntity<ApiResponse<List<DiagnosticReportResponseDTO>>> getAllReports() {
        List<DiagnosticReportResponseDTO> dtoList = diagnosticReportService.getAllDiagnosticReports();
        return ResponseEntity.ok(new ApiResponse<>(200, "Reports retrieved successfully", dtoList));
    }

    @GetMapping("/labtech/{labTechId}")
    public ResponseEntity<ApiResponse<List<DiagnosticReportResponseDTO>>> getAllReportsByLabTechId(@PathVariable int labTechId) {
        List<DiagnosticReportResponseDTO> dtoList = diagnosticReportService.getAllDiagnosticReportsByLabTechId(labTechId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Reports for lab technician retrieved successfully", dtoList));
    }

    @GetMapping("/view/{patientId}")
    public ResponseEntity<ApiResponse<DiagnosticReportResponseDTO>> getReportByPatientId(@PathVariable int patientId) {
        DiagnosticReportResponseDTO dtoList = diagnosticReportService.getDiagnosticReportByPatientId(patientId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Report for patient retrieved successfully", dtoList));
    }

    @GetMapping("/{reportId}")
    public ResponseEntity<ApiResponse<DiagnosticReportResponseDTO>> getReportById(@PathVariable int reportId) {
        DiagnosticReportResponseDTO dto = diagnosticReportService.getDiagnosticReportById(reportId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Report retrieved successfully", dto));
    }

    @DeleteMapping("/{reportId}/delete")
    public ResponseEntity<ApiResponse<Void>> deleteReport(@PathVariable int reportId) {
        diagnosticReportService.deleteDiagnosticReport(reportId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Report deleted successfully", null));
    }
}
