package system.hospital.exceptions;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// Assuming these classes are in their respective packages
// For this snippet, they are defined here for context
class UserRegistrationDTO {
    public String username, password, email, userType, licenseNumber;
}

class UserResponseDTO {
    public String status, message;
    public Object data;
}

class ResourceAlreadyExistsException extends RuntimeException {
    public ResourceAlreadyExistsException(String message) {
        super(message);
    }
}

class User {
    private int userId;
    public User(int userId) { this.userId = userId; }
    public int getUserId() { return userId; }
}

class Doctor {}
class UserRepository {
    public boolean existsByUsername(String username) { return false; }
    public boolean existsByEmail(String email) { return false; }
    public User save(User user) { return user; }
}

class DoctorRepository {
    public boolean existsByLicenseNumber(String licenseNumber) { return false; }
    public Doctor save(Doctor doctor) { return doctor; }
}

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void testRegisterUser_Success_Patient() {
        // Arrange
        UserRegistrationDTO dto = new UserRegistrationDTO();
        dto.username = "testuser";
        dto.email = "test@example.com";
        dto.userType = "Patient";

        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(new User(1));

        // Act
        UserResponseDTO response = userService.registerUser(dto);

        // Assert
        assertEquals("SUCCESS", response.status);
        verify(userRepository, times(1)).save(any(User.class));
        verify(doctorRepository, never()).existsByLicenseNumber(anyString());
    }

    @Test
    void testRegisterUser_Success_Doctor() {
        // Arrange
        UserRegistrationDTO dto = new UserRegistrationDTO();
        dto.username = "dr.smith";
        dto.email = "dr.smith@hospital.com";
        dto.userType = "Doctor";
        dto.licenseNumber = "LIC-54321";

        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(doctorRepository.existsByLicenseNumber(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(new User(1));

        // Act
        UserResponseDTO response = userService.registerUser(dto);

        // Assert
        assertEquals("SUCCESS", response.status);
        verify(userRepository, times(1)).save(any(User.class));
        verify(doctorRepository, times(1)).existsByLicenseNumber(dto.licenseNumber);
        verify(doctorRepository, times(1)).save(any(Doctor.class));
    }

    @Test
    void testRegisterUser_ThrowsException_UsernameExists() {
        // Arrange
        UserRegistrationDTO dto = new UserRegistrationDTO();
        dto.username = "existing_user";
        dto.email = "new_email@example.com";

        when(userRepository.existsByUsername(dto.username)).thenReturn(true);

        // Act & Assert
        assertThrows(ResourceAlreadyExistsException.class, () -> userService.registerUser(dto));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testRegisterUser_ThrowsException_EmailExists() {
        // Arrange
        UserRegistrationDTO dto = new UserRegistrationDTO();
        dto.username = "new_user";
        dto.email = "existing_email@example.com";

        when(userRepository.existsByUsername(dto.username)).thenReturn(false);
        when(userRepository.existsByEmail(dto.email)).thenReturn(true);

        // Act & Assert
        assertThrows(ResourceAlreadyExistsException.class, () -> userService.registerUser(dto));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testRegisterUser_ThrowsException_LicenseNumberExists() {
        // Arrange
        UserRegistrationDTO dto = new UserRegistrationDTO();
        dto.username = "dr.new";
        dto.email = "dr.new@hospital.com";
        dto.userType = "Doctor";
        dto.licenseNumber = "LIC-99999";

        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(doctorRepository.existsByLicenseNumber(dto.licenseNumber)).thenReturn(true);

        // Act & Assert
        assertThrows(ResourceAlreadyExistsException.class, () -> userService.registerUser(dto));
        verify(userRepository, never()).save(any(User.class));
        verify(doctorRepository, never()).save(any(Doctor.class));
    }
}