package system.hospital.mappers;

import system.hospital.dto.DoctorDetailsDTO;
import system.hospital.dto.MedicalRecordEntryDTO;
import system.hospital.dto.MedicalRecordResponseDTO;
import system.hospital.dto.PatientDetailsDTO;
import system.hospital.entities.Doctor;
import system.hospital.entities.MedicalRecordEntry;
import system.hospital.entities.Patient;

import java.time.LocalDateTime;

public class MedicalRecordMapper {
    public static MedicalRecordEntry toEntity(MedicalRecordEntryDTO dto, Doctor doctor, Patient patient) {
        MedicalRecordEntry medicalRecordEntry= new MedicalRecordEntry();
        medicalRecordEntry.setRecordType(dto.getRecordType());
        medicalRecordEntry.setEntryDate(LocalDateTime.now());
        medicalRecordEntry.setNotes(dto.getNotes());
        medicalRecordEntry.setDoctor(doctor);
        medicalRecordEntry.setPatient(patient);
        medicalRecordEntry.setTreatmentPlan(dto.getTreatmentPlan());
        medicalRecordEntry.setDiagnosis(dto.getDiagnosis());
        medicalRecordEntry.setSymptoms(dto.getSymptoms());
        return medicalRecordEntry;
    }

    public static MedicalRecordResponseDTO toDto(MedicalRecordEntry medicalRecordEntry, DoctorDetailsDTO doctorDetailsDTO, PatientDetailsDTO patientDetailsDTO) {
        MedicalRecordResponseDTO dto = new MedicalRecordResponseDTO();
        dto.setRecordType(medicalRecordEntry.getRecordType());
        dto.setEntryDate(medicalRecordEntry.getEntryDate());
        dto.setNotes(medicalRecordEntry.getNotes());
        dto.setDoctorDetailsDTO(doctorDetailsDTO);
        dto.setPatientDetailsDTO(patientDetailsDTO);
        dto.setTreatmentPlan(medicalRecordEntry.getTreatmentPlan());
        dto.setDiagnosis(medicalRecordEntry.getDiagnosis());
        dto.setSymptoms(medicalRecordEntry.getSymptoms());
        return dto;
    }
}
