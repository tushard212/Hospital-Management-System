package system.hospital.mappers;

import system.hospital.dto.PatientDetailsDTO;
import system.hospital.entities.Patient;
import system.hospital.entities.User;

public class PatientMapper {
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
}
