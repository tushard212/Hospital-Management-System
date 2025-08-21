package system.hospital.repository;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @InjectMocks
    private DoctorService doctorService;

    // A hypothetical DoctorService class for demonstration. In a real project,
    // this would be a separate, public class.
    public static class DoctorService {
        private final DoctorRepository doctorRepository;

        public DoctorService(DoctorRepository doctorRepository) {
            this.doctorRepository = doctorRepository;
        }

        public boolean existsByLicenseNumber(String licenseNumber) {
            return doctorRepository.existsByLicenseNumber(licenseNumber);
        }

        public long countDoctorsByDepartment(int departmentId) {
            return doctorRepository.countByDepartment_DepartmentId(departmentId);
        }
    }

    // A hypothetical DoctorRepository interface
    public interface DoctorRepository {
        boolean existsByLicenseNumber(String licenseNumber);
        long countByDepartment_DepartmentId(int departmentId);
    }

    @Test
    void testExistsByLicenseNumber_whenDoctorExists_shouldReturnTrue() {
        // Arrange: Define the behavior of the mocked repository
        String licenseNumber = "LIC12345";
        when(doctorRepository.existsByLicenseNumber(licenseNumber)).thenReturn(true);

        // Act: Call the service method
        boolean result = doctorService.existsByLicenseNumber(licenseNumber);

        // Assert: Verify the result and mock interactions
        assertTrue(result);
        verify(doctorRepository, times(1)).existsByLicenseNumber(licenseNumber);
    }

    @Test
    void testExistsByLicenseNumber_whenDoctorDoesNotExist_shouldReturnFalse() {
        // Arrange
        String licenseNumber = "LIC98765";
        when(doctorRepository.existsByLicenseNumber(licenseNumber)).thenReturn(false);

        // Act
        boolean result = doctorService.existsByLicenseNumber(licenseNumber);

        // Assert
        assertFalse(result);
        verify(doctorRepository, times(1)).existsByLicenseNumber(licenseNumber);
    }

    @Test
    void testCountDoctorsByDepartment_shouldReturnCorrectCount() {
        // Arrange
        int departmentId = 5;
        long expectedCount = 10;
        when(doctorRepository.countByDepartment_DepartmentId(departmentId)).thenReturn(expectedCount);

        // Act
        long result = doctorService.countDoctorsByDepartment(departmentId);

        // Assert
        assertEquals(expectedCount, result);
        verify(doctorRepository, times(1)).countByDepartment_DepartmentId(departmentId);
    }
}