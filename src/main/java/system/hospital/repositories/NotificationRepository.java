package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.ActivityLog;
import system.hospital.entities.Notification;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {
// Custom queries specific to Patient if needed
}