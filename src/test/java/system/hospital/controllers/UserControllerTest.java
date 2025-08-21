package system.hospital.controllers;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

// ---- DTOs and ApiResponse (simplified for the example) ----
class UserRegistrationDTO {}
class UserResponseDTO {
    public int userId = 1;
}
class ApiResponse<T> {
    public int status;
    public String message;
    public T data;

    public ApiResponse(int status, String message, T data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }
}

// ---- Service and Controller contracts ----
interface UserService {
    UserResponseDTO registerUser(UserRegistrationDTO dto);
}

class UserController {
    private final UserService userService;

    // Required for @InjectMocks to work with constructor injection
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // e.g. @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserResponseDTO>> registerUser(UserRegistrationDTO dto) {
        UserResponseDTO saved = userService.registerUser(dto);

        ApiResponse<UserResponseDTO> body =
                new ApiResponse<>(201, "User registered successfully", saved);

        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }
}

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private UserRegistrationDTO mockDto;
    private UserResponseDTO mockResponseDto;

    @BeforeEach
    void setUp() {
        // Arrange: prepare DTOs
        mockDto = new UserRegistrationDTO();
        mockResponseDto = new UserResponseDTO();
        mockResponseDto.userId = 42;

        // Stub service method to return the DTO (service returns DTO, not ApiResponse)
        when(userService.registerUser(mockDto)).thenReturn(mockResponseDto);
    }

    @Test
    void testRegisterUser_Success() {
        // Act
        ResponseEntity<ApiResponse<UserResponseDTO>> responseEntity = userController.registerUser(mockDto);

        // Assert
        assertNotNull(responseEntity);
        assertEquals(HttpStatus.CREATED, responseEntity.getStatusCode());

        ApiResponse<UserResponseDTO> body = responseEntity.getBody();
        assertNotNull(body);
        assertEquals(201, body.status);
        assertEquals("User registered successfully", body.message);
        assertNotNull(body.data);
        assertEquals(mockResponseDto.userId, body.data.userId);

        // Verify interaction
        verify(userService, times(1)).registerUser(mockDto);
        verifyNoMoreInteractions(userService);
    }
}
