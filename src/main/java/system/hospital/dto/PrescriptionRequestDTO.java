package system.hospital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionRequestDTO {
    @NotNull(message = "Medical Record ID is required")
    private int recordEntryId;
    @NotNull(message = "Medication Name is required")
    private String medicationName;
    private int prescriptionId;
    private String dosage;
    private String frequency;
    private String duration;
    private String instructions;
}

