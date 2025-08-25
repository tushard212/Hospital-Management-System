package system.hospital.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.*;
import system.hospital.entities.*;
import system.hospital.exceptions.AccessDeniedException;
import system.hospital.exceptions.ResourceNotFoundException;
import system.hospital.mappers.DoctorMapper;
import system.hospital.mappers.MedicalRecordMapper;
import system.hospital.mappers.PatientMapper;
import system.hospital.mappers.PrescriptionMapper;
import system.hospital.repositories.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
//done
@Service
public class PrescriptionService {
    @Autowired
    private MedicalRecordEntryRepository medicalRecordEntryRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;
    @Autowired
    private ActivityLogService activityLogService;

    public List<PrescriptionResponseDTO> addPrescriptions(List<PrescriptionRequestDTO> prescriptionRequestDTOS) {
        return prescriptionRequestDTOS.stream().map(dto -> {
            MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(dto.getRecordEntryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + dto.getRecordEntryId() + " not found."));
            Doctor doctor = doctorRepository.findById(recordEntry.getDoctor().getDoctorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
            Patient patient = patientRepository.findById(recordEntry.getPatient().getPatientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + recordEntry.getPatient().getPatientId() + " not found."));

            if (!doctor.getApprovalStatus().equalsIgnoreCase("approved")) {
                throw new AccessDeniedException("Doctor is not yet approved. Action cannot be performed.");
            }

            Prescription prescription = PrescriptionMapper.toEntity(dto, doctor, patient, recordEntry);

            Prescription savedPrescription = prescriptionRepository.save(prescription);
            User admin = new User();
            admin.setUserId(3); // example ID
            admin.setUsername("admin");
            admin.setUserType("ADMIN");

            String ipAddress = "192.168.1.100";

            activityLogService.logPrescriptionCreation(admin, savedPrescription.getPrescriptionId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);


            return PrescriptionMapper.toDto(savedPrescription);
        }).collect(Collectors.toList());
    }

    public List<PrescriptionResponseDTO> updatePrescription(List<PrescriptionRequestDTO> dtoList) {
        return dtoList.stream().map(dto -> {
            Prescription prescription = prescriptionRepository.findById(dto.getPrescriptionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Prescription with ID: " + dto.getPrescriptionId() + " not found."));
            MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(dto.getRecordEntryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + dto.getRecordEntryId() + " not found."));
            Doctor doctor = doctorRepository.findById(recordEntry.getDoctor().getDoctorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
            Patient patient = patientRepository.findById(recordEntry.getPatient().getPatientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + recordEntry.getPatient().getPatientId() + " not found."));

            if (!doctor.getApprovalStatus().equalsIgnoreCase("approved")) {
                throw new AccessDeniedException("Doctor is not yet approved. Action cannot be performed.");
            }

            prescription.setDoctor(doctor);
            prescription.setDuration(dto.getDuration());
            prescription.setPatient(patient);
            prescription.setMedicalRecordEntry(recordEntry);
            prescription.setDosage(dto.getDosage());
            prescription.setFrequency(dto.getFrequency());
            prescription.setMedicationName(dto.getMedicationName());
            prescription.setInstructions(dto.getInstructions());

            Prescription updatedPrescription = prescriptionRepository.save(prescription);
            User patientUser = userRepository.findById(patient.getPatientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient user not found with ID: " + patient.getPatientId()));

            notificationService.createPrescriptionNotification(patientUser, doctor.getUser().getUsername());
            User admin = new User();
            admin.setUserId(3); // example ID
            admin.setUsername("admin");
            admin.setUserType("ADMIN");

            String ipAddress = "192.168.1.100";

            activityLogService.logPrescriptionUpdate(admin, updatedPrescription.getPrescriptionId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);


            return PrescriptionMapper.toDto(updatedPrescription);
        }).collect(Collectors.toList());
    }

    public List<PrescriptionResponseDTO> getAllPrescriptions() {
        List<PrescriptionResponseDTO> result = prescriptionRepository.findAll().stream()
                .map(PrescriptionMapper::toDto)
                .collect(Collectors.toList());

        if(result.isEmpty()){
            throw new ResourceNotFoundException("No Prescriptions present.");
        }
        // Assume admin and IP
        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logAllPrescriptionsAccess(admin, result.size(), ipAddress);

        return result;
    }


    public PrescriptionResponseDTO getPrescriptionById(int prescriptionId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription with ID: " + prescriptionId + " not found."));

        // Assume admin and IP
        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logPrescriptionAccess(admin, prescriptionId, ipAddress);

        return PrescriptionMapper.toDto(prescription);
    }

    public void deletePrescription(int prescriptionId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Prescription not found with ID: " + prescriptionId));

        prescriptionRepository.delete(prescription);

        // Assume admin and IP
        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logPrescriptionDeletion(admin, prescription.getPrescriptionId(), ipAddress);
    }

    public List<PrescriptionResponseDTO> getAllPrescriptionsByPatientId(int prescriptionId) {
        List<PrescriptionResponseDTO> result = prescriptionRepository.findAllByPatient_PatientId(prescriptionId).stream()
                .map(PrescriptionMapper::toDto)
                .collect(Collectors.toList());

        if(result.isEmpty()){
            throw new ResourceNotFoundException("No Prescriptions found.");
        }
        // Assume admin and IP
        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logAllPrescriptionsAccess(admin, result.size(), ipAddress);

        return result;
    }
}
