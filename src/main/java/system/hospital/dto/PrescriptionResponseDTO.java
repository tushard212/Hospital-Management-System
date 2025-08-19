package system.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionResponseDTO {
    //patient
    private String patientName;
    private String phoneNumber;
    //doctor
    private String doctorName;
    //medical record
    private String diagnosis;
    private String symptoms;
    //prescriptions
    private String medicationName;
    private String dosage;
    private String frequency;
    private String duration;
    private String instructions;
}
