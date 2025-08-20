package system.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiagnosticReportDTO {
    @NotNull(message = "Request ID is required")
    private int requestId;
    @NotNull(message = "Lab Technician ID is required")
    private int labTechId;
    @NotNull(message = "Test Type ID is required")
    private int testTypeId;
    @NotBlank(message = "Results summary is required")
    private String resultsSummary;
    private String detailedResults;
}

