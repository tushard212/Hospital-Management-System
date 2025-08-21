package system.hospital.repository;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class AppointmentRepositoryTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    // A hypothetical AppointmentService class for demonstration. In a real project,
    // this would be a separate, public class.
    public static class AppointmentService {
        private final AppointmentRepository appointmentRepository;

        public AppointmentService(AppointmentRepository appointmentRepository) {
            this.appointmentRepository = appointmentRepository;
        }

        public boolean existsByPatientIdAndAppointmentDateTime(Long patientId, LocalDateTime dateTime) {
            return appointmentRepository.existsByPatientIdAndAppointmentDateTime(patientId, dateTime);
        }
    }

    // A hypothetical AppointmentRepository interface
    public interface AppointmentRepository {
        boolean existsByPatientIdAndAppointmentDateTime(Long patientId, LocalDateTime appointmentDateTime);
    }

    @Test
    void testExistsByPatientIdAndAppointmentDateTime_whenAppointmentExists_shouldReturnTrue() {
        // Arrange: Define test data and mock the repository's behavior
        Long patientId = 123L;
        LocalDateTime appointmentTime = LocalDateTime.of(2025, 12, 25, 10, 0);

        when(appointmentRepository.existsByPatientIdAndAppointmentDateTime(patientId, appointmentTime))
                .thenReturn(true);

        // Act: Call the service method
        boolean result = appointmentService.existsByPatientIdAndAppointmentDateTime(patientId, appointmentTime);

        // Assert: Verify the result and mock interactions
        assertTrue(result);
        verify(appointmentRepository, times(1)).existsByPatientIdAndAppointmentDateTime(patientId, appointmentTime);
    }

    @Test
    void testExistsByPatientIdAndAppointmentDateTime_whenAppointmentDoesNotExist_shouldReturnFalse() {
        // Arrange
        Long patientId = 456L;
        LocalDateTime appointmentTime = LocalDateTime.of(2025, 12, 26, 11, 0);

        when(appointmentRepository.existsByPatientIdAndAppointmentDateTime(patientId, appointmentTime))
                .thenReturn(false);

        // Act
        boolean result = appointmentService.existsByPatientIdAndAppointmentDateTime(patientId, appointmentTime);

        // Assert
        assertFalse(result);
        verify(appointmentRepository, times(1)).existsByPatientIdAndAppointmentDateTime(patientId, appointmentTime);
    }
}