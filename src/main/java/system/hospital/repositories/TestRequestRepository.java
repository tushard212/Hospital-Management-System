package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.TestRequest;
import system.hospital.entities.TestType;

@Repository
public interface TestRequestRepository extends JpaRepository<TestRequest, Integer> {
// Custom queries specific to Patient if needed
}