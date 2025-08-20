package system.hospital.mappers;

import system.hospital.dto.LabTechDetailsDTO;
import system.hospital.entities.User;

public class LabTechMapper {
    public static LabTechDetailsDTO toLabTechDetailsDTO(User user) {
        return new LabTechDetailsDTO(
                user.getUserId(),
                user.getFirstName() + " " + user.getLastName(),
                user.getPhoneNumber(),
                user.getEmail()
        );
    }
}
