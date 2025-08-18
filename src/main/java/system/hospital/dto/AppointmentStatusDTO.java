package system.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentStatusDTO {
    @NotBlank(message = "New status is required")
    private String newStatus; // e.g., "Confirmed", "Rescheduled","Cancelled"
    private String cancellationReason; // Required if status is "Cancelled"
}

