package system.hospital.mappers;

import system.hospital.dto.*;
import system.hospital.entities.*;

import java.time.LocalDateTime;

public class DiagnosticReportMapper {
    public static DiagnosticReport toEntity(DiagnosticReportDTO dto, LabTechnician labTech, TestRequest testRequest) {
        DiagnosticReport diagnosticReport= new DiagnosticReport();
        diagnosticReport.setReportDate(LocalDateTime.now());
        diagnosticReport.setTestType(testRequest.getTestType());
        diagnosticReport.setDetailedResults(dto.getDetailedResults());
        diagnosticReport.setResultsSummary(dto.getResultsSummary());
        diagnosticReport.setLabTechnician(labTech);
        diagnosticReport.setTestRequest(testRequest);
        return diagnosticReport;
    }

    public static DiagnosticReportResponseDTO toDto(DiagnosticReport diagnosticReport,LabTechDetailsDTO labTechDetailsDTO, TestRequestResponseDTO responseDTO) {
        DiagnosticReportResponseDTO dto = new DiagnosticReportResponseDTO();
        dto.setDetailedResults(diagnosticReport.getDetailedResults());
        dto.setResultsSummary(diagnosticReport.getResultsSummary());
        dto.setLabTechDetailsDTO(labTechDetailsDTO);
        dto.setTestRequestResponseDTO(responseDTO);
//        dto.setTestTypeResponseDTO(responseDTO.getTestTypeResponseDTO());
        return dto;
    }
}
