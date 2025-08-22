package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.TestRequest;
import system.hospital.entities.TestType;

import java.util.List;

@Repository
public interface TestRequestRepository extends JpaRepository<TestRequest, Integer> {
    List<TestRequest> findAllByDoctor_DoctorId(int doctorId);
}