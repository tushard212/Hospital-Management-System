package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.Doctor;
import system.hospital.entities.Prescription;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Integer> {
// Custom queries specific to Patient if needed
}