package system.hospital.mappers;

import system.hospital.dto.DoctorDetailsDTO;
import system.hospital.entities.Doctor;
import system.hospital.entities.User;

public class DoctorMapper {
    public static DoctorDetailsDTO toDoctorDetailsDTO(User user, Doctor doctor) {
        return new DoctorDetailsDTO(
                user.getUserId(),
                user.getFirstName() + " " + user.getLastName(),
                user.getPhoneNumber(),
                doctor.getSpecialization()
        );
    }
}
