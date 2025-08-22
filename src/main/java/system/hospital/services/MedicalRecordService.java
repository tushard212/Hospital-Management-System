package system.hospital.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.*;
import system.hospital.entities.*;
import system.hospital.exceptions.AccessDeniedException;
import system.hospital.exceptions.ResourceNotFoundException;
import system.hospital.mappers.*;
import system.hospital.repositories.*;

import javax.print.Doc;
import java.util.List;
import java.util.stream.Collectors;

//done
@Service
public class MedicalRecordService {

    @Autowired
    private MedicalRecordEntryRepository medicalRecordEntryRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ActivityLogService activityLogService;

    public MedicalRecordResponseDTO createMedicalRecord(MedicalRecordEntryDTO dto) {
        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + dto.getDoctorId() + " not found."));
        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + dto.getPatientId() + " not found."));
        User doctorUSer = userRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + dto.getDoctorId() + " not found."));
        User patientUser = userRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + dto.getPatientId() + " not found."));

        if (!doctor.getApprovalStatus().equalsIgnoreCase("approved")) {
            throw new AccessDeniedException("Doctor is not yet approved. Action cannot be performed.");
        }

        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUSer, doctor);
        MedicalRecordEntry medicalRecordEntry = MedicalRecordMapper.toEntity(dto, doctor, patient);

        MedicalRecordEntry saved = medicalRecordEntryRepository.save(medicalRecordEntry);
        User admin = new User();
        admin.setUserId(1); // example ID
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logMedicalRecordCreation(admin, saved.getRecordEntryId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);


        return MedicalRecordMapper.toDto(saved, doctorDetailsDTO, patientDetailsDTO);
    }

    public MedicalRecordResponseDTO updateMedicalRecord(int recordId, MedicalRecordUpdateDTO dto) {
        MedicalRecordEntry medicalRecordEntry = medicalRecordEntryRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Medical Record not found with ID: " + recordId));
        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + dto.getDoctorId() + " not found."));
        Patient patient = patientRepository.findById(medicalRecordEntry.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + medicalRecordEntry.getPatient().getPatientId() + " not found."));
        User doctorUSer = userRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + dto.getDoctorId() + " not found."));
        User patientUser = userRepository.findById(medicalRecordEntry.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + medicalRecordEntry.getPatient().getPatientId() + " not found."));

        if (!doctor.getApprovalStatus().equalsIgnoreCase("approved")) {
            throw new AccessDeniedException("Doctor is not yet approved. Action cannot be performed.");
        }

        medicalRecordEntry.setRecordType(dto.getRecordType());
        medicalRecordEntry.setSymptoms(dto.getSymptoms());
        medicalRecordEntry.setNotes(dto.getNotes());
        medicalRecordEntry.setDoctor(doctor);
        medicalRecordEntry.setTreatmentPlan(dto.getTreatmentPlan());
        medicalRecordEntry.setDiagnosis(dto.getDiagnosis());
        MedicalRecordEntry savedRecord = medicalRecordEntryRepository.save(medicalRecordEntry);
        User admin = new User();
        admin.setUserId(3); // Example admin ID
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logMedicalRecordUpdate(admin, savedRecord.getRecordEntryId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);


        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUSer, doctor);
        return MedicalRecordMapper.toDto(savedRecord, doctorDetailsDTO, patientDetailsDTO);
    }

    public List<MedicalRecordResponseDTO> getAllMedicalRecords() {
        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        List<MedicalRecordEntry> medicalRecordEntries = medicalRecordEntryRepository.findAll();
        List<MedicalRecordResponseDTO> medicalRecordResponseDTOS = medicalRecordEntries
                .stream()
                .map(medicalRecordEntry -> {
                    Doctor doctor = doctorRepository.findById(medicalRecordEntry.getDoctor().getDoctorId())
                            .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + medicalRecordEntry.getDoctor().getDoctorId() + " not found."));
                    Patient patient = patientRepository.findById(medicalRecordEntry.getPatient().getPatientId())
                            .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + medicalRecordEntry.getPatient().getPatientId() + " not found."));
                    User doctorUSer = userRepository.findById(medicalRecordEntry.getDoctor().getDoctorId())
                            .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + medicalRecordEntry.getDoctor().getDoctorId() + " not found."));
                    User patientUser = userRepository.findById(medicalRecordEntry.getPatient().getPatientId())
                            .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + medicalRecordEntry.getPatient().getPatientId() + " not found."));

                    PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
                    DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUSer, doctor);

                    return MedicalRecordMapper.toDto(medicalRecordEntry, doctorDetailsDTO, patientDetailsDTO);

                })
                .collect(Collectors.toList());
        activityLogService.logMedicalRecordAccess(admin, medicalRecordEntries.size(), ipAddress);
        return medicalRecordResponseDTOS;
    }

    public MedicalRecordResponseDTO getMedicalRecord(int recordId) {
        MedicalRecordEntry medicalRecordEntry = medicalRecordEntryRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + recordId + " not found."));
        Doctor doctor = doctorRepository.findById(medicalRecordEntry.getDoctor().getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + medicalRecordEntry.getDoctor().getDoctorId() + " not found."));
        Patient patient = patientRepository.findById(medicalRecordEntry.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + medicalRecordEntry.getPatient().getPatientId() + " not found."));
        User doctorUSer = userRepository.findById(medicalRecordEntry.getDoctor().getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + medicalRecordEntry.getDoctor().getDoctorId() + " not found."));
        User patientUser = userRepository.findById(medicalRecordEntry.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + medicalRecordEntry.getPatient().getPatientId() + " not found."));

        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUSer, doctor);
        User admin = new User();
        admin.setUserId(3);
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logMedicalRecordAccess(admin, 1, ipAddress);


        return MedicalRecordMapper.toDto(medicalRecordEntry, doctorDetailsDTO, patientDetailsDTO);
    }

    public void deleteMedicalRecord(int recordId) {
        MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Medical Record not found with ID: " + recordId));

        medicalRecordEntryRepository.delete(recordEntry);

        // Activity logging
        User admin = new User();
        admin.setUserId(3); // Example admin ID
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logMedicalRecordDeletion(
                admin,
                recordId,
                recordEntry.getDoctor().getDoctorId(),
                recordEntry.getPatient().getPatientId(),
                ipAddress
        );
    }

    public List<MedicalRecordResponseDTO> getAllMedicalRecordsByDoctorId(int doctorId) {
        Doctor doctor1 = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + doctorId + " not found."));
        User user = userRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + doctorId + " not found."));
        List<MedicalRecordEntry> medicalRecordEntries = medicalRecordEntryRepository.findAllByDoctor_DoctorId(doctorId);
        if (medicalRecordEntries.isEmpty()) {
            throw new ResourceNotFoundException("no medical records present ");
        }

        List<MedicalRecordResponseDTO> medicalRecordResponseDTOS = medicalRecordEntries.stream()
                .map(medicalRecordEntry -> {
                    Doctor doctor = doctorRepository.findById(medicalRecordEntry.getDoctor().getDoctorId())
                            .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + medicalRecordEntry.getDoctor().getDoctorId() + " not found."));
                    Patient patient = patientRepository.findById(medicalRecordEntry.getPatient().getPatientId())
                            .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + medicalRecordEntry.getPatient().getPatientId() + " not found."));
                    User doctorUSer = userRepository.findById(medicalRecordEntry.getDoctor().getDoctorId())
                            .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + medicalRecordEntry.getDoctor().getDoctorId() + " not found."));
                    User patientUser = userRepository.findById(medicalRecordEntry.getPatient().getPatientId())
                            .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + medicalRecordEntry.getPatient().getPatientId() + " not found."));

                    PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
                    DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUSer, doctor);
//                    activityLogService.logMedicalRecordAccess(admin, medicalRecordEntry.getRecordEntryId(), doctor.getDoctorId(), patient.getPatientId(), ipAddress);

                    return MedicalRecordMapper.toDto(medicalRecordEntry, doctorDetailsDTO, patientDetailsDTO);
                })
                .collect(Collectors.toList());
        String ipAddress = "192.168.1.100";
        activityLogService.logMedicalRecordAccess(user, medicalRecordEntries.size(), ipAddress);


        return medicalRecordResponseDTOS;
    }
}
