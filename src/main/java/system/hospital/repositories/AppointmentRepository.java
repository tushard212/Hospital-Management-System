package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.Appointment;

import java.time.LocalDateTime;
import java.util.List;
@Repository
public interface AppointmentRepository extends
        JpaRepository<Appointment, Long> {
    List<Appointment> findByPatient_PatientId(Long patientId);
    List<Appointment>
    findByDoctor_DoctorIdAndAppointmentDateTimeBetween(Long doctorId,
                                                       LocalDateTime start, LocalDateTime end);
// Add more custom query methods as needed for specific business logic
}
