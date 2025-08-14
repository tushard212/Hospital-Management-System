package system.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequestDTO {
    @NotNull(message = "Patient ID is required")
    private int patientId;
    @NotNull(message = "Doctor ID is required")
    private int doctorId;
    @NotNull(message = "Appointment date and time is required")
    private LocalDateTime appointmentDateTime;
    @NotBlank(message = "Reason for visit is required")
    private String reasonForVisit;
}

