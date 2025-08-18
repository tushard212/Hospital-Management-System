package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.Doctor;
import system.hospital.entities.HospitalDepartment;

@Repository
public interface HospitalDepartmentRepository extends JpaRepository<HospitalDepartment, Integer> {
    boolean existsByDepartmentName(String departmentName);
}