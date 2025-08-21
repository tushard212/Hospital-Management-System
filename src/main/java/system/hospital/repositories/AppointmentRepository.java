package system.hospital.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import system.hospital.entities.Appointment;

import java.time.LocalDateTime;
import java.util.List;
@Repository
public interface AppointmentRepository extends
        JpaRepository<Appointment, Integer> {
    List<Appointment> findByPatient_PatientId(Long patientId);
    boolean existsByPatient_PatientIdAndAppointmentDateTime(int patientId, LocalDateTime appointmentDateTime);
    List<Appointment> findAllByDoctor_DoctorId(int doctorId);
    List<Appointment> findAllByPatient_PatientId(int patientId);
    List<Appointment>
    findByDoctor_DoctorIdAndAppointmentDateTimeBetween(Long doctorId,
                                                       LocalDateTime start, LocalDateTime end);
}
