package system.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MedicalRecordResponseDTO {
    private String diagnosis;
    private String symptoms;
    private LocalDateTime entryDate;
    private String treatmentPlan;
    private String notes;
    private String recordType;
    private PatientDetailsDTO patientDetailsDTO;
    private DoctorDetailsDTO doctorDetailsDTO;
}
