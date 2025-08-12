package system.hospital.entities;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Long notificationId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_user_id", nullable = false)
    private User recipientUser;
    @Column(name = "sender_type", length = 50)
    private String senderType;
    @Column(name = "notification_type", nullable = false, length = 50)
    private String notificationType;
    @Column(name = "message", nullable = false, columnDefinition =
            "TEXT")
    private String message;
    @Column(name = "sent_timestamp", nullable = false)
    private LocalDateTime sentTimestamp = LocalDateTime.now();
    @Column(name = "status", length = 20)
    private String status = "Pending";
    @Column(name = "delivery_method", length = 20)
    private String deliveryMethod;
// Getters and Setters
//...
}