package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.Admin;
import system.hospital.entities.Doctor;
import system.hospital.entities.MedicalRecordEntry;

import java.util.List;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Integer> {
    boolean existsByLicenseNumber(String licenseNumber);
    int countByDepartment_DepartmentId(int departmentId);


}