package system.hospital.mappers;

import system.hospital.dto.UserRegistrationDTO;
import system.hospital.dto.UserResponseDTO;
import system.hospital.entities.Admin;
import system.hospital.entities.Doctor;
import system.hospital.entities.LabTechnician;
import system.hospital.entities.User;

import java.time.LocalDateTime;

public class UserMapper {

    public static User toEntity(UserRegistrationDTO dto, String passwordSalt, String passwordHash) {
        User user = new User();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setUsername(dto.getUsername());
        user.setPasswordSalt(passwordSalt);
        user.setPasswordHash(passwordHash);
        user.setEmail(dto.getEmail());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setCreationDate(LocalDateTime.now());
        user.setLastLoginDate(LocalDateTime.now());
        user.setIsActive(true);
        user.setUserType(dto.getUserType());
        return user;
    }

    public static UserResponseDTO toDto(User user, Doctor doctor, Admin admin, LabTechnician labTechnician) {
        UserResponseDTO userResponseDTO = new UserResponseDTO();

        userResponseDTO.setFirstName(user.getFirstName());
        userResponseDTO.setLastName(user.getLastName());
        userResponseDTO.setUsername(user.getUsername());
        userResponseDTO.setEmail(user.getEmail());
        userResponseDTO.setPhoneNumber(user.getPhoneNumber());
        userResponseDTO.setActive(user.getIsActive());
        userResponseDTO.setUserType(user.getUserType());

        // Set doctor-specific fields if doctor is not null
        if (doctor != null) {
            userResponseDTO.setLicenseNumber(doctor.getLicenseNumber());
            userResponseDTO.setSpecialization(doctor.getSpecialization());
            if (doctor.getDepartment() != null) {
                userResponseDTO.setDepartmentName(doctor.getDepartment().getDepartmentName());
            }
        }

        if (admin != null) {
            userResponseDTO.setProfileDetails(admin.getProfileDetails());
        }

        // Set lab technician-specific fields if needed
        if (labTechnician != null) {
            if (labTechnician.getDepartment() != null) {
                userResponseDTO.setDepartmentName(labTechnician.getDepartment().getDepartmentName());
            }
            userResponseDTO.setProfileDetails(labTechnician.getProfileDetails()); // if you have this field
        }

        return userResponseDTO;
    }

}
