package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.HospitalDepartment;
import system.hospital.entities.MedicalRecordEntry;

@Repository
public interface MedicalRecordEntryRepository extends JpaRepository<MedicalRecordEntry, Integer> {
// Custom queries specific to Patient if needed
}