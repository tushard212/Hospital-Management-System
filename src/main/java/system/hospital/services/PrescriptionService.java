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

@Service
public class PrescriptionService {
    @Autowired
    private MedicalRecordEntryRepository medicalRecordEntryRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    public List<PrescriptionResponseDTO> addPrescriptions(List<PrescriptionRequestDTO> prescriptionRequestDTOS) {
        return prescriptionRequestDTOS.stream().map(dto-> {
            MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(dto.getRecordEntryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + dto.getRecordEntryId() + " not found."));
            Doctor doctor = doctorRepository.findById(recordEntry.getDoctor().getDoctorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + recordEntry.getDoctor().getDoctorId() + " not found."));
            Patient patient = patientRepository.findById(recordEntry.getPatient().getPatientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + recordEntry.getPatient().getPatientId() + " not found."));
//            User doctorUSer = userRepository.findById(dto.getDoctorId())
//                    .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " + dto.getDoctorId() + " not found."));
//            User patientUser = userRepository.findById(dto.getPatientId())
//                    .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + dto.getPatientId() + " not found."));

            if (!doctor.getApprovalStatus().equalsIgnoreCase("approved")) {
                throw new AccessDeniedException("Doctor is not yet approved. Action cannot be performed.");
            }

            Prescription prescription = PrescriptionMapper.toEntity(dto, doctor, patient,recordEntry);

            Prescription savedPrescription = prescriptionRepository.save(prescription);
            return PrescriptionMapper.toDto(savedPrescription);
        }).collect(Collectors.toList());
    }

    public List<PrescriptionResponseDTO> updatePrescription(List<PrescriptionRequestDTO> dtoList) {
        return dtoList.stream().map(dto-> {
            Prescription prescription=prescriptionRepository.findById(dto.getPrescriptionId())
                    .orElseThrow(()->new ResourceNotFoundException("Prescription with ID: "+dto.getPrescriptionId()+" not found."));
            MedicalRecordEntry recordEntry = medicalRecordEntryRepository.findById(dto.getRecordEntryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medical Record with ID: " + dto.getRecordEntryId() + " not found."));
            Doctor doctor = doctorRepository.findById(recordEntry.getDoctor().getDoctorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor with ID: " +recordEntry.getDoctor().getDoctorId() + " not found."));
            Patient patient = patientRepository.findById(recordEntry.getPatient().getPatientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient with ID: " + recordEntry.getPatient().getPatientId()+ " not found."));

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
            return PrescriptionMapper.toDto(updatedPrescription);
        }).collect(Collectors.toList());
    }

    public List<PrescriptionResponseDTO> getAllPrescriptions() {
        return prescriptionRepository.findAll().stream()
                .map(PrescriptionMapper::toDto)
                .collect(Collectors.toList());
    }

    public PrescriptionResponseDTO getPrescriptionById(int id) {
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription with ID: " + id + " not found."));
        return PrescriptionMapper.toDto(prescription);
    }

    public void deletePrescription(int id) {
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prescription not found with ID: " + id));
        prescriptionRepository.delete(prescription);
    }
}
