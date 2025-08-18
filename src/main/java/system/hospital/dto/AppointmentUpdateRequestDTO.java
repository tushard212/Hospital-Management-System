package system.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentUpdateRequestDTO {
    @NotNull(message = "Patient ID is required")
    private int doctorId;
    @NotBlank(message = "Status is required")
    private String status;
    private LocalDateTime appointmentDateTime;
    private String cancellationReason;
}
