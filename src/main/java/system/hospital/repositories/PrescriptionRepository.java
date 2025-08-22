package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.Doctor;
import system.hospital.entities.MedicalRecordEntry;
import system.hospital.entities.Prescription;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Integer> {
    List<Prescription> findByMedicalRecordEntry(MedicalRecordEntry entry);
    List<Prescription>findAllByPatient_PatientId(int patientId);
}