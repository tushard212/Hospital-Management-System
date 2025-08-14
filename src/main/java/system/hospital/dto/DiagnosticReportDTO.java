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
    private Long requestId;
    @NotNull(message = "Lab Technician ID is required")
    private Long labTechId;
    @NotBlank(message = "Results summary is required")
    private String resultsSummary;
    private String detailedResults;
}

