package system.hospital.repositories;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.DiagnosticReport;
import system.hospital.entities.TestType;

@Repository
public interface DiagnosticReportRepository extends JpaRepository<DiagnosticReport, Integer> {
    boolean existsByTestRequest_RequestId(int requestId);
}