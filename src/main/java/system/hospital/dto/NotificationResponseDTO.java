package system.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponseDTO {
    private String status;     // e.g., "SUCCESS", "ERROR", "WARNING"
    private String message;    // Human-readable message
    private String code;       // Optional: internal code like "USER_CREATED", "USER_EXISTS"
    private Object data;       // Optional: any payload (e.g., user info, log details)
}