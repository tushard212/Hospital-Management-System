package system.hospital.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationDTO {
    private int notificationId;
    private int recipientUserId;
    private String senderType;
    private String notificationType;
    private String message;
    private LocalDateTime sentTimestamp;
    private String status;
    private String deliveryMethod;
}