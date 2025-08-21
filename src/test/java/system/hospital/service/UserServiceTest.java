//package system.hospital.service;
//
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import system.hospital.dto.UserResponseDTO;
//import system.hospital.entities.Doctor;
//import system.hospital.entities.User;
//import system.hospital.repositories.*;
//import system.hospital.services.ActivityLogService;
//import system.hospital.mappers.UserMapper;
//
//import jakarta.servlet.http.HttpServletRequest;
//import system.hospital.services.UserService;
//
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class UserServiceTest {
//
//    @InjectMocks
//    public  UserService userService;
//
//    @Mock
//    public UserRepository userRepository;
//    @Mock
//    public DoctorRepository doctorRepository;
//    @Mock
//    public AdminRepository adminRepository;
//    @Mock
//    public PatientRepository patientRepository;
//    @Mock
//    public LabTechnicianRepository labTechRepository;
//    @Mock
//    public ActivityLogService activityLogService;
//    @Mock
//    public HttpServletRequest request;
//
//    @Test
//    void testGetUserById_asDoctor_success() {
//        // Arrange
//        int userId = 1;
//        User user = new User();
//        user.setUserType("Doctor");
//        user.setUserId(userId); // assuming userId is defined earlier
//
//
//        Doctor doctor = new Doctor();
//        doctor.setUser(user);
//        doctor.setLicenseNumber("LIC123");
//
//        UserResponseDTO expectedResponse = new UserResponseDTO();
//        expectedResponse.setUsername("drsmith");
//
//        // Mocking
//        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
//        when(doctorRepository.findById(userId)).thenReturn(Optional.of(doctor));
//        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
//        when(UserMapper.toDto(user, doctor, null, null, null)).thenReturn(expectedResponse);
//
//        // Act
//        UserResponseDTO actualResponse = userService.getUserById(userId);
//
//        // Assert
//        assertNotNull(actualResponse);
//        assertEquals("drsmith", actualResponse.getUsername());
//        verify(userRepository).findById(userId);
//        verify(doctorRepository).findById(userId);
//        verify(activityLogService).logUserAccessById(user, "127.0.0.1");
//    }
//}
