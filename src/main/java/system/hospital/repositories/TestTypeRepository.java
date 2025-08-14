package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.Patient;
import system.hospital.entities.TestType;

@Repository
public interface TestTypeRepository extends JpaRepository<TestType, Integer> {
// Custom queries specific to Patient if needed
}