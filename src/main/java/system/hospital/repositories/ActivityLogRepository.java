package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.ActivityLog;
import system.hospital.entities.DiagnosticReport;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Integer> {
// Custom queries specific to Patient if needed
}