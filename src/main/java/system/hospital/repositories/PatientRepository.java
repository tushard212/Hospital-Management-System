package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Integer> {
// Custom queries specific to Patient if needed
}