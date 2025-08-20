package system.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DiagnosticReportResponseDTO {
    private LabTechDetailsDTO labTechDetailsDTO;
    private TestRequestResponseDTO testRequestResponseDTO;
//    private TestTypeResponseDTO testTypeResponseDTO;
    private String detailedResults;
    private String resultsSummary;
}
