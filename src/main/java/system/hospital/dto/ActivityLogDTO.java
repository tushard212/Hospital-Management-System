package system.hospital.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ActivityLogDTO {
    private int logId;
    private int userId;
    private String actionType;
    private LocalDateTime actionTimestamp;
    private String details;
    private String ipAddress;
}