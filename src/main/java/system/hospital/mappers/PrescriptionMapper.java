package system.hospital.mappers;

import system.hospital.dto.*;
import system.hospital.entities.Doctor;
import system.hospital.entities.MedicalRecordEntry;
import system.hospital.entities.Patient;
import system.hospital.entities.Prescription;

import java.time.LocalDateTime;

public class PrescriptionMapper {
    public static Prescription toEntity(PrescriptionRequestDTO dto, Doctor doctor,Patient patient,MedicalRecordEntry recordEntry) {
        Prescription prescription= new Prescription();
        prescription.setDoctor(doctor);
        prescription.setDuration(dto.getDuration());
        prescription.setPatient(patient);
        prescription.setMedicalRecordEntry(recordEntry);
        prescription.setDosage(dto.getDosage());
        prescription.setPrescriptionDate(LocalDateTime.now());
        prescription.setFrequency(dto.getFrequency());
        prescription.setMedicationName(dto.getMedicationName());
        prescription.setInstructions(dto.getInstructions());
        return prescription;
    }

    public static PrescriptionResponseDTO toDto(Prescription prescription) {
        PrescriptionResponseDTO dto = new PrescriptionResponseDTO();
        dto.setDoctorName(prescription.getDoctor().getUser().getFirstName()+" "+prescription.getDoctor().getUser().getLastName());
        dto.setDuration(prescription.getDuration());
        dto.setPatientName(prescription.getPatient().getUser().getFirstName()+" "+prescription.getPatient().getUser().getLastName());
        dto.setPhoneNumber(prescription.getPatient().getUser().getPhoneNumber());
        dto.setDiagnosis(prescription.getMedicalRecordEntry().getDiagnosis());
        dto.setSymptoms(prescription.getMedicalRecordEntry().getSymptoms());
        dto.setDosage(prescription.getDosage());
        dto.setFrequency(prescription.getFrequency());
        dto.setMedicationName(prescription.getMedicationName());
        dto.setInstructions(prescription.getInstructions());
        return dto;
    }
}
