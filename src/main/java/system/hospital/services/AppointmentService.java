package system.hospital.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.*;
import system.hospital.entities.*;
import system.hospital.exceptions.AccessDeniedException;
import system.hospital.exceptions.ResourceAlreadyExistsException;
import system.hospital.exceptions.ResourceNotFoundException;
import system.hospital.mappers.AppointmentMapper;
import system.hospital.mappers.DepartmentMapper;
import system.hospital.repositories.AppointmentRepository;
import system.hospital.repositories.DoctorRepository;
import system.hospital.repositories.PatientRepository;
import system.hospital.repositories.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AppointmentService {
    @Autowired
    public AppointmentRepository appointmentRepository;

    @Autowired
    public PatientRepository patientRepository;

    @Autowired
    public UserRepository userRepository;

    @Autowired
    public DoctorRepository doctorRepository;

    public AppointmentResponseDTO addAppointment(AppointmentRequestDTO dto) throws IllegalArgumentException {
        boolean exists = appointmentRepository.existsByPatient_PatientIdAndAppointmentDateTime(
                dto.getPatientId(), dto.getAppointmentDateTime()
        );

        if (exists) {
            throw new IllegalArgumentException("Appointment already exists for this patient at the specified date and time.");
        }

        Patient patient=patientRepository.findById(dto.getPatientId())
                .orElseThrow(()->new ResourceNotFoundException("Patient with ID: "+dto.getPatientId()+" does not exist."));

        Appointment appointment = AppointmentMapper.toEntity(dto,patient);

        Appointment savedAppointment = appointmentRepository.save(appointment);

        return AppointmentMapper.toDto(savedAppointment);
    }

    public List<AllAppointmentResponseDTO> getAllAppointments() {
        List<Appointment> appointments = appointmentRepository.findAll();

        if (appointments.isEmpty()) {
            throw new ResourceNotFoundException("No appointments found in the system.");
        }

        return appointments.stream().map(appointment -> {
            User patientUser = userRepository.findById(appointment.getPatient().getPatientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + appointment.getPatient().getPatientId() + " does not exist."));

            Patient patient=patientRepository.findById(appointment.getPatient().getPatientId())
                    .orElseThrow(()->new ResourceNotFoundException("Patient with id: "+appointment.getPatient().getPatientId()+" not found."));

            DoctorDetailsDTO doctorDetails = null;
            if (appointment.getDoctor() != null) {
                int doctorId = appointment.getDoctor().getDoctorId();

                Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
                User doctorUser = userRepository.findById(doctorId).orElse(null);

                if (doctor != null && doctorUser != null) {
                    doctorDetails = AppointmentMapper.toDoctorDetailsDTO(doctorUser, doctor);
                }
            }

            PatientDetailsDTO patientDetails = AppointmentMapper.toPatientDetailsDTO(patientUser, patient);
            return AppointmentMapper.toDtoAll(appointment,patientDetails,doctorDetails);
        }).collect(Collectors.toList());
    }
}
