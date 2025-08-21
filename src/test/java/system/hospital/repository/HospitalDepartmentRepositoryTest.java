package system.hospital.repository;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class HospitalDepartmentRepositoryTest {

    @Mock
    private HospitalDepartmentRepository hospitalDepartmentRepository;

    @InjectMocks
    private HospitalDepartmentService hospitalDepartmentService;

    // A hypothetical HospitalDepartmentService class for demonstration.
    public static class HospitalDepartmentService {
        private final HospitalDepartmentRepository hospitalDepartmentRepository;

        public HospitalDepartmentService(HospitalDepartmentRepository hospitalDepartmentRepository) {
            this.hospitalDepartmentRepository = hospitalDepartmentRepository;
        }

        public boolean existsByDepartmentName(String departmentName) {
            return hospitalDepartmentRepository.existsByDepartmentName(departmentName);
        }
    }

    // A hypothetical HospitalDepartmentRepository interface
    public interface HospitalDepartmentRepository {
        boolean existsByDepartmentName(String departmentName);
    }

    @Test
    void testExistsByDepartmentName_whenDepartmentExists_shouldReturnTrue() {
        // Arrange: Define test data and mock repository behavior
        String departmentName = "Cardiology";
        when(hospitalDepartmentRepository.existsByDepartmentName(departmentName)).thenReturn(true);

        // Act: Call the service method
        boolean result = hospitalDepartmentService.existsByDepartmentName(departmentName);

        // Assert: Verify the outcome
        assertTrue(result);
        verify(hospitalDepartmentRepository, times(1)).existsByDepartmentName(departmentName);
    }

    @Test
    void testExistsByDepartmentName_whenDepartmentDoesNotExist_shouldReturnFalse() {
        // Arrange
        String departmentName = "Neurology";
        when(hospitalDepartmentRepository.existsByDepartmentName(departmentName)).thenReturn(false);

        // Act
        boolean result = hospitalDepartmentService.existsByDepartmentName(departmentName);

        // Assert
        assertFalse(result);
        verify(hospitalDepartmentRepository, times(1)).existsByDepartmentName(departmentName);
    }
}