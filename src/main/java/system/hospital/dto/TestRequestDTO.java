package system.hospital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestRequestDTO {
    @NotNull(message = "Patient ID is required")
    private int patientId;
    @NotNull(message = "Doctor ID is required")
    private int doctorId;
    @NotNull(message = "Test Type ID is required")
    private int testTypeId;
    private int recordEntryId; // Optional link to MedicalRecordEntry
    private String clinicalNotes;
}

