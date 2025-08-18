package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.Doctor;
import system.hospital.entities.LabTechnician;

@Repository
public interface LabTechnicianRepository extends JpaRepository<LabTechnician, Integer> {
    int countByDepartment_DepartmentId(int departmentId);
}