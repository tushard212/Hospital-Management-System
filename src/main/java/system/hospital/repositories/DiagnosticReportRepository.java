package system.hospital.repositories;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.DiagnosticReport;
import system.hospital.entities.TestType;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiagnosticReportRepository extends JpaRepository<DiagnosticReport, Integer> {
    boolean existsByTestRequest_RequestId(int requestId);
    List<DiagnosticReport> findAllByLabTechnician_LabTechId(int labTechId);
    Optional<DiagnosticReport> findByTestRequest_Patient_PatientId(int patientId);
}