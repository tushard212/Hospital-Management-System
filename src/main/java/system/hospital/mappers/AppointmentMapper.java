package system.hospital.mappers;

import system.hospital.dto.*;
import system.hospital.entities.Appointment;
import system.hospital.entities.Doctor;
import system.hospital.entities.Patient;
import system.hospital.entities.User;

public class AppointmentMapper {
    public static Appointment toEntity(AppointmentRequestDTO dto, Patient patient) {
        Appointment appointment = new Appointment();
        appointment.setAppointmentDateTime(dto.getAppointmentDateTime());
        appointment.setReasonForVisit(dto.getReasonForVisit());
        appointment.setPatient(patient);
        return appointment;
    }

    public static AppointmentResponseDTO toDto(Appointment appointment) {
        AppointmentResponseDTO appointmentResponseDTO = new AppointmentResponseDTO();

        appointmentResponseDTO.setAppointmentDateTime(appointment.getAppointmentDateTime());
        appointmentResponseDTO.setReasonForVisit(appointment.getReasonForVisit());
        appointmentResponseDTO.setPatientId(appointment.getPatient().getPatientId());

        return appointmentResponseDTO;
    }

    public static PatientDetailsDTO toPatientDetailsDTO(User user, Patient patient) {
        return new PatientDetailsDTO(
                user.getUserId(),
                user.getFirstName() + " " + user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber(),
                patient.getGender(),
                patient.getDateOfBirth().toString(),
                patient.getAddress(),
                patient.getMedicalHistorySummary(),
                patient.getFeedback()
        );
    }

    public static DoctorDetailsDTO toDoctorDetailsDTO(User user, Doctor doctor) {
        return new DoctorDetailsDTO(
                user.getUserId(),
                user.getFirstName() + " " + user.getLastName(),
                user.getPhoneNumber(),
                doctor.getSpecialization()
        );
    }

    public static AllAppointmentResponseDTO toDtoAll(Appointment appointment,PatientDetailsDTO patientDetailsDTO, DoctorDetailsDTO doctorDetailsDTO) {
        AllAppointmentResponseDTO appointmentResponseDTO = new AllAppointmentResponseDTO();

        appointmentResponseDTO.setAppointmentDateTime(appointment.getAppointmentDateTime());
        appointmentResponseDTO.setReasonForVisit(appointment.getReasonForVisit());
        appointmentResponseDTO.setPatientDetails(patientDetailsDTO);
        appointmentResponseDTO.setDoctorDetailsDTO(doctorDetailsDTO);
        appointmentResponseDTO.setStatus(appointment.getStatus());

        return appointmentResponseDTO;
    }
}
