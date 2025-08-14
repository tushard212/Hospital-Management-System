package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.Admin;
import system.hospital.entities.Patient;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Integer> {
// Custom queries specific to Patient if needed
}