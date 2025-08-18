package system.hospital.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import system.hospital.entities.Doctor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AllAppointmentResponseDTO {
    private PatientDetailsDTO patientDetails;
    private DoctorDetailsDTO doctorDetailsDTO;
    private Doctor doctor;
    private LocalDateTime appointmentDateTime;
    private String reasonForVisit;
    private String status;
}
