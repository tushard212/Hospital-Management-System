package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.Doctor;

@Repository
public interface PrescriptionRepository extends JpaRepository<PrescriptionRepository, Integer> {
// Custom queries specific to Patient if needed
}