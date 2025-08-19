package system.hospital.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.*;
import system.hospital.entities.*;
import system.hospital.exceptions.AccessDeniedException;
import system.hospital.exceptions.IncorrectInputException;
import system.hospital.exceptions.ResourceNotFoundException;
import system.hospital.mappers.AppointmentMapper;
import system.hospital.mappers.DoctorMapper;
import system.hospital.mappers.PatientMapper;
import system.hospital.repositories.AppointmentRepository;
import system.hospital.repositories.DoctorRepository;
import system.hospital.repositories.PatientRepository;
import system.hospital.repositories.UserRepository;

import javax.print.Doc;
import java.util.InputMismatchException;
import java.util.List;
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

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ActivityLogService  activityLogService;

    public AppointmentResponseDTO bookAppointment(AppointmentRequestDTO dto) throws IllegalArgumentException {
        boolean exists = appointmentRepository.existsByPatient_PatientIdAndAppointmentDateTime(
                dto.getPatientId(), dto.getAppointmentDateTime()
        );

        if (exists) {
            throw new IllegalArgumentException("Appointment already exists for this patient at the specified date and time.");
        }

        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + dto.getPatientId() + " does not exist."));

        Appointment appointment = AppointmentMapper.toEntity(dto, patient);

        Appointment savedAppointment = appointmentRepository.save(appointment);
        User patientUser = patient.getUser(); // assuming Patient has a User reference
        notificationService.createAppointmentNotification(patientUser, savedAppointment.getAppointmentDateTime());

        // Activity logging
        User admin = new User();
        admin.setUserId(1);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logAppointmentBooking(admin, savedAppointment.getAppointmentId(), patient.getPatientId(), ipAddress);

        return AppointmentMapper.toDto(savedAppointment);
    }

    public AllAppointmentResponseDTO updateAppointment(int appointmentId, AppointmentUpdateRequestDTO updateDTO) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                        .orElseThrow(() -> new RuntimeException("Appointment not found with ID:" + appointmentId));
        Doctor doctor=doctorRepository.findById(updateDTO.getDoctorId())
                .orElseThrow(()->new ResourceNotFoundException("Doctor with ID: "+updateDTO.getDoctorId()+" does not exist."));
        if(!doctor.getApprovalStatus().equalsIgnoreCase("approved")){
            throw new AccessDeniedException("Only approved doctors can book appointment with patient.");
        }
        String status=updateDTO.getStatus().trim();
        if(status.equalsIgnoreCase("rescheduled") && (appointment.getStatus().equalsIgnoreCase("confirmed") || appointment.getStatus().equalsIgnoreCase("rescheduled"))){
            appointment.setStatus(status);
            appointment.setAppointmentDateTime(updateDTO.getAppointmentDateTime());
            appointment.setDoctor(doctor);
        }else if(status.equalsIgnoreCase("confirmed")){
            appointment.setStatus(status);
            appointment.setDoctor(doctor);
        }else if(status.equalsIgnoreCase("cancelled") && (appointment.getStatus().equalsIgnoreCase("confirmed") || appointment.getStatus().equalsIgnoreCase("cancelled"))){
            appointment.setStatus(status);
            appointment.setCancellationReason(updateDTO.getCancellationReason());
        }
        else{
            throw new IncorrectInputException("Status can't be other than 'rescheduled,confirmed,cancelled'.");
        }
        User patientUser = userRepository.findById(appointment.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + appointment.getPatient().getPatientId() + " does not exist."));
        Patient patient = patientRepository.findById(appointment.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with id: " + appointment.getPatient().getPatientId() + " not found."));

        Appointment updatedAppointment = appointmentRepository.save(appointment);
        // Notify patient
        String message;
        switch (status.toLowerCase()) {
            case "rescheduled":
                message = "Your appointment has been rescheduled to " + updateDTO.getAppointmentDateTime() + ".";
                break;
            case "confirmed":
                message = "Your appointment has been confirmed with Dr. " + doctor.getUser().getUsername() + ".";
                break;
            case "cancelled":
                message = "Your appointment has been cancelled. Reason: " + updateDTO.getCancellationReason();
                break;
            default:
                message = "Your appointment status has been updated.";
        }

        notificationService.createAppointmentUpdateNotification2(patientUser, message);

        User doctorUser = userRepository.findById(updatedAppointment.getDoctor().getDoctorId()).orElse(null);

        DoctorDetailsDTO doctorDetails = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
        PatientDetailsDTO patientDetails = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        User admin = new User();
        admin.setUserId(1);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logAppointmentUpdate(admin, appointmentId, doctor.getDoctorId(), patient.getPatientId(), status, ipAddress);



        return AppointmentMapper.toDtoAll(appointment, patientDetails, doctorDetails);
    }

    public List<AllAppointmentResponseDTO> getAllAppointments() {
        List<Appointment> appointments = appointmentRepository.findAll();

        if (appointments.isEmpty()) {
            throw new ResourceNotFoundException("No appointments found in the system.");
        }
        User admin = new User();
        admin.setUserId(1);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        return appointments.stream().map(appointment -> {
            User patientUser = userRepository.findById(appointment.getPatient().getPatientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + appointment.getPatient().getPatientId() + " does not exist."));

            Patient patient = patientRepository.findById(appointment.getPatient().getPatientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient with id: " + appointment.getPatient().getPatientId() + " not found."));

            DoctorDetailsDTO doctorDetails = null;
            if (appointment.getDoctor() != null) {
                int doctorId = appointment.getDoctor().getDoctorId();

                Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
                User doctorUser = userRepository.findById(doctorId).orElse(null);

                if (doctor != null && doctorUser != null) {
                    doctorDetails = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
                }
            }

            PatientDetailsDTO patientDetails = PatientMapper.toPatientDetailsDTO(patientUser, patient);
            activityLogService.logAppointmentAccess(admin, appointment.getAppointmentId(), appointment.getDoctor() != null ? appointment.getDoctor().getDoctorId() : -1, patient.getPatientId(), ipAddress);

            return AppointmentMapper.toDtoAll(appointment, patientDetails, doctorDetails);
        }).collect(Collectors.toList());
    }

    public AllAppointmentResponseDTO getAppointmentById(int id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment with ID: " + id + " not found."));

        User patientUser = userRepository.findById(appointment.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + appointment.getPatient().getPatientId() + " does not exist."));

        Patient patient = patientRepository.findById(appointment.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with id: " + appointment.getPatient().getPatientId() + " not found."));

        DoctorDetailsDTO doctorDetails = null;
        if (appointment.getDoctor() != null) {
            int doctorId = appointment.getDoctor().getDoctorId();

            Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
            User doctorUser = userRepository.findById(doctorId).orElse(null);

            if (doctor != null && doctorUser != null) {
                doctorDetails = DoctorMapper.toDoctorDetailsDTO(doctorUser, doctor);
            }
        }

        PatientDetailsDTO patientDetails = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        User admin = new User();
        admin.setUserId(1);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logAppointmentAccess(admin, appointment.getAppointmentId(),
                appointment.getDoctor() != null ? appointment.getDoctor().getDoctorId() : -1, patient.getPatientId(), ipAddress);

        return AppointmentMapper.toDtoAll(appointment, patientDetails, doctorDetails);
    }
}
