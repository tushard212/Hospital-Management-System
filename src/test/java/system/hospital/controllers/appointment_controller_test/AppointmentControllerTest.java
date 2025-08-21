package system.hospital.controllers.appointment_controller_test;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

// ---- DTOs & Response (simplified for demo) ----
class AppointmentRequestDTO {
    public int patientId;
    public LocalDateTime appointmentDateTime;
    public String reasonForVisit;
}

class AppointmentResponseDTO {
    public int patientId;
    public LocalDateTime appointmentDateTime;
    public String reasonForVisit;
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

// ---- Service & Controller under test ----
class AppointmentService {
    public AppointmentResponseDTO bookAppointment(AppointmentRequestDTO dto) {
        return new AppointmentResponseDTO();
    }
}

class AppointmentController {
    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    public ResponseEntity<ApiResponse<AppointmentResponseDTO>> bookAppointment(AppointmentRequestDTO appointmentDTO) {
        AppointmentResponseDTO savedAppointment = appointmentService.bookAppointment(appointmentDTO);

        ApiResponse<AppointmentResponseDTO> response = new ApiResponse<>(
                201,
                "Appointment added successfully",
                savedAppointment
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

@ExtendWith(MockitoExtension.class)
public class AppointmentControllerTest {

    @Mock
    private AppointmentService appointmentService;

    @InjectMocks
    private AppointmentController appointmentController;

    private AppointmentRequestDTO mockRequestDto;
    private AppointmentResponseDTO mockResponseDto;

    @BeforeEach
    void setUp() {
        mockRequestDto = new AppointmentRequestDTO();
        mockRequestDto.patientId = 1;
        mockRequestDto.appointmentDateTime = LocalDateTime.of(2025, 12, 25, 10, 0);
        mockRequestDto.reasonForVisit = "Regular checkup";

        mockResponseDto = new AppointmentResponseDTO();
        mockResponseDto.patientId = 1;
        mockResponseDto.appointmentDateTime = LocalDateTime.of(2025, 12, 25, 10, 0);
        mockResponseDto.reasonForVisit = "Regular checkup";

        when(appointmentService.bookAppointment(mockRequestDto)).thenReturn(mockResponseDto);
    }

    @Test
    void testBookAppointment_Success() {
        // Act
        ResponseEntity<ApiResponse<AppointmentResponseDTO>> responseEntity =
                appointmentController.bookAppointment(mockRequestDto);

        // Assert
        assertNotNull(responseEntity);
        assertEquals(HttpStatus.CREATED, responseEntity.getStatusCode());

        ApiResponse<AppointmentResponseDTO> body = responseEntity.getBody();
        assertNotNull(body);
        assertEquals(201, body.status);
        assertEquals("Appointment added successfully", body.message);
        assertNotNull(body.data);
        assertEquals(1, body.data.patientId);
        assertEquals(LocalDateTime.of(2025, 12, 25, 10, 0), body.data.appointmentDateTime);
        assertEquals("Regular checkup", body.data.reasonForVisit);

        // Verify argument passed & interactions
        ArgumentCaptor<AppointmentRequestDTO> captor = ArgumentCaptor.forClass(AppointmentRequestDTO.class);
        verify(appointmentService, times(1)).bookAppointment(captor.capture());
        AppointmentRequestDTO passed = captor.getValue();
        assertEquals(1, passed.patientId);
        assertEquals(LocalDateTime.of(2025, 12, 25, 10, 0), passed.appointmentDateTime);
        assertEquals("Regular checkup", passed.reasonForVisit);

        verifyNoMoreInteractions(appointmentService);
    }
}
