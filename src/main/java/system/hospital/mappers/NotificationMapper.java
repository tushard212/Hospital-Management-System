package system.hospital.mappers;

import system.hospital.dto.NotificationDTO;
import system.hospital.entities.Notification;
import system.hospital.entities.User;

public class NotificationMapper {

    public static Notification toEntity(NotificationDTO dto, User recipientUser) {
        Notification notification = new Notification();
        notification.setRecipientUser(recipientUser);
        notification.setSenderType(dto.getSenderType());
        notification.setNotificationType(dto.getNotificationType());
        notification.setMessage(dto.getMessage());
        notification.setSentTimestamp(dto.getSentTimestamp());
        notification.setStatus(dto.getStatus());
        notification.setDeliveryMethod(dto.getDeliveryMethod());
        return notification;
    }

    public static NotificationDTO toDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setNotificationId(notification.getNotificationId());
        dto.setRecipientUserId(notification.getRecipientUser().getUserId());
        dto.setSenderType(notification.getSenderType());
        dto.setNotificationType(notification.getNotificationType());
        dto.setMessage(notification.getMessage());
        dto.setSentTimestamp(notification.getSentTimestamp());
        dto.setStatus(notification.getStatus());
        dto.setDeliveryMethod(notification.getDeliveryMethod());
        return dto;
    }
}