package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.ActivityLog;

@Repository
public interface NotificationRepository extends JpaRepository<NotificationRepository, Integer> {
// Custom queries specific to Patient if needed
}