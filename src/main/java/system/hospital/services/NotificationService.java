package system.hospital.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.NotificationDTO;
import system.hospital.entities.Notification;
import system.hospital.entities.User;
import system.hospital.exceptions.ResourceNotFoundException;
import system.hospital.mappers.NotificationMapper;
import system.hospital.repositories.NotificationRepository;
import system.hospital.repositories.UserRepository;

import java.time.LocalDateTime;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;


    @Autowired
    private UserRepository userRepository;
    public NotificationDTO createRegistrationNotification(User user) {
        NotificationDTO dto = new NotificationDTO();
        dto.setRecipientUserId(user.getUserId());
        dto.setSenderType("System");
        dto.setNotificationType("Registration");
        dto.setMessage("Welcome " + user.getUsername() + "! Your account has been successfully created.");
        dto.setSentTimestamp(LocalDateTime.now());
        dto.setStatus("Pending");
        dto.setDeliveryMethod("SMS");

        Notification notification = NotificationMapper.toEntity(dto, user);
        Notification saved = notificationRepository.save(notification);
        return NotificationMapper.toDTO(saved);
    }


    public NotificationDTO createUpdateNotification(User user) {
        NotificationDTO dto = new NotificationDTO();
        dto.setRecipientUserId(user.getUserId());
        dto.setSenderType("System");
        dto.setNotificationType("ProfileUpdate");
        dto.setMessage("Hi " + user.getUsername() + ", your profile has been successfully updated.");
        dto.setSentTimestamp(LocalDateTime.now());
        dto.setStatus("Pending");
        dto.setDeliveryMethod("Email");

        Notification notification = NotificationMapper.toEntity(dto, user);
        Notification saved = notificationRepository.save(notification);
        return NotificationMapper.toDTO(saved);

    }

    public NotificationDTO createDepartmentAddedNotification(int adminUserId, String departmentName) {
        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found with ID: " + adminUserId));

        NotificationDTO dto = new NotificationDTO();
        dto.setRecipientUserId(admin.getUserId());
        dto.setSenderType("System");
        dto.setNotificationType("DepartmentCreation");
        dto.setMessage("Department '" + departmentName + "' has been successfully added.");
        dto.setSentTimestamp(LocalDateTime.now());
        dto.setStatus("Pending");
        dto.setDeliveryMethod("Email");

        Notification notification = NotificationMapper.toEntity(dto, admin);
        Notification saved = notificationRepository.save(notification);
        return NotificationMapper.toDTO(saved);
    }

}