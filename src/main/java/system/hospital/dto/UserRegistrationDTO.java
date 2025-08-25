package system.hospital.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationDTO {
    @NotBlank(message = "Username is required")
    @Size(min = 4, max = 50, message = "Username must be between 4 and 50 characters")
    private String username;
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;
    @NotBlank(message = "First name is required")
    private String firstName;
    @NotBlank(message = "Last name is required")
    private String lastName;
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    @NotBlank(message = "Phone Number is required")
    private String phoneNumber; // Optional
    @NotBlank(message = "User Type is required")
    private String userType;
// Fields specific to Patient registration (can be null for
//    Doctor/LabTech)
    private LocalDate dateOfBirth;
    private String gender;
    private String address;
// Fields specific to Doctor registration (can be null for
//    Patient/LabTech)
    private String specialization;
    private String licenseNumber;
    private String departmentName;
// private Long departmentId; // If department is selected during
//    registration
    private String profileDetails;
}
