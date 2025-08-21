package system.hospital.repository;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import system.hospital.repositories.DiagnosticReportRepository;

@ExtendWith(MockitoExtension.class)
public class DiagnosticReportServiceTest {

    @Mock
    private static DiagnosticReportRepository diagnosticReportRepository;

    @InjectMocks
    private DiagnosticReportService diagnosticReportService;

    // A hypothetical service class to be tested
    // This would be in a separate file, but is included here for context
    public static class DiagnosticReportService {
        public boolean hasReportForRequest(int requestId) {
            return diagnosticReportRepository.existsByTestRequest_RequestId(requestId);
        }
    }

    @Test
    void testHasReportForRequest_whenReportExists_shouldReturnTrue() {
        // Arrange
        int requestId = 101;
        when(diagnosticReportRepository.existsByTestRequest_RequestId(requestId)).thenReturn(true);

        // Act
        boolean result = diagnosticReportService.hasReportForRequest(requestId);

        // Assert
        assertTrue(result);
        verify(diagnosticReportRepository, times(1)).existsByTestRequest_RequestId(requestId);
    }

    @Test
    void testHasReportForRequest_whenReportDoesNotExist_shouldReturnFalse() {
        // Arrange
        int requestId = 102;
        when(diagnosticReportRepository.existsByTestRequest_RequestId(requestId)).thenReturn(false);

        // Act
        boolean result = diagnosticReportService.hasReportForRequest(requestId);

        // Assert
        assertFalse(result);
        verify(diagnosticReportRepository, times(1)).existsByTestRequest_RequestId(requestId);
    }
}