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

    public MedicalRecordResponseDTO createMedicalRecord(MedicalRecordEntryDTO dto) {
        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + dto.getDoctorId() + " not found."));
        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + dto.getPatientId() + " not found."));
        User doctorUSer = userRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + dto.getDoctorId() + " not found."));
        User patientUser = userRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + dto.getPatientId() + " not found."));

        if(!doctor.getApprovalStatus().equalsIgnoreCase("approved")){
            throw new AccessDeniedException("Doctor is not yet approved. Action cannot be performed.");
        }

        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUSer, doctor);
        MedicalRecordEntry medicalRecordEntry = MedicalRecordMapper.toEntity(dto, doctor, patient);

        MedicalRecordEntry saved = medicalRecordEntryRepository.save(medicalRecordEntry);
        return MedicalRecordMapper.toDto(saved, doctorDetailsDTO, patientDetailsDTO);
    }

    public MedicalRecordResponseDTO updateMedicalRecord(int id, MedicalRecordUpdateDTO dto) {
        MedicalRecordEntry medicalRecordEntry = medicalRecordEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medical Record not found with ID: " + id));
        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + dto.getDoctorId() + " not found."));
        Patient patient = patientRepository.findById(medicalRecordEntry.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + medicalRecordEntry.getPatient().getPatientId() + " not found."));
        User doctorUSer = userRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + dto.getDoctorId() + " not found."));
        User patientUser = userRepository.findById(medicalRecordEntry.getPatient().getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + medicalRecordEntry.getPatient().getPatientId() + " not found."));

        if(!doctor.getApprovalStatus().equalsIgnoreCase("approved")){
            throw new AccessDeniedException("Doctor is not yet approved. Action cannot be performed.");
        }

        medicalRecordEntry.setRecordType(dto.getRecordType());
        medicalRecordEntry.setSymptoms(dto.getSymptoms());
        medicalRecordEntry.setNotes(dto.getNotes());
        medicalRecordEntry.setDoctor(doctor);
        medicalRecordEntry.setTreatmentPlan(dto.getTreatmentPlan());
        medicalRecordEntry.setDiagnosis(dto.getDiagnosis());
        MedicalRecordEntry savedRecord = medicalRecordEntryRepository.save(medicalRecordEntry);

        PatientDetailsDTO patientDetailsDTO = PatientMapper.toPatientDetailsDTO(patientUser, patient);
        DoctorDetailsDTO doctorDetailsDTO = DoctorMapper.toDoctorDetailsDTO(doctorUSer, doctor);
        return MedicalRecordMapper.toDto(savedRecord, doctorDetailsDTO, patientDetailsDTO);
    }

    public List<MedicalRecordResponseDTO> getAllMedicalRecords() {
        return medicalRecordEntryRepository.findAll().stream()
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
    }

    public MedicalRecordResponseDTO getMedicalRecord(int id) {
        MedicalRecordEntry medicalRecordEntry = medicalRecordEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + id + " not found."));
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
    }

    public void deleteMedicalRecord(int id) {
        MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medical Record not found with ID: " + id));
        medicalRecordEntryRepository.delete(recordEntry);
    }
}
