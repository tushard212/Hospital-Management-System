package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.HospitalDepartment;
import system.hospital.entities.MedicalRecordEntry;

import java.util.List;

@Repository
public interface MedicalRecordEntryRepository extends JpaRepository<MedicalRecordEntry, Integer> {
// Custom queries specific to Patient if needed
List<MedicalRecordEntry> findAllByDoctor_DoctorId(int doctorId);
}