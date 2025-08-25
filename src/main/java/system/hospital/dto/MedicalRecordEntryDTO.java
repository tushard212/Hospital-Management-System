package system.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordEntryDTO {
    @NotNull(message = "Patient ID is required")
    private int patientId;
    @NotNull(message = "Doctor ID is required")
    private int doctorId;
    @NotBlank(message = "Diagnosis is required")
    private String diagnosis;
    @NotBlank(message = "Symptoms is required")
    private String symptoms;
    private String treatmentPlan;
    private String notes;
    @NotBlank(message = "Record type is required")
    private String recordType;
}

