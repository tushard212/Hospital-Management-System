package system.hospital.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponseDTO {
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String phoneNumber;
    private boolean isActive;
    private String userType;
    private String approvalStatus;
    //patient
    private String gender;
    private LocalDate dateOfBirth;
    private String address;
    //doctor/labTech
    private String specialization;
    private String licenseNumber;
    private String departmentName;
    private String profileDetails;
    private NotificationDTO notificationDTO;
}

