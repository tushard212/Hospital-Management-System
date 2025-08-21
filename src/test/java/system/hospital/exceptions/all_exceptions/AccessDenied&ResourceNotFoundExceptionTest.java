package system.hospital.exceptions.all_exceptions;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

// Domain classes
class User {}

class UserRepository {
    public Optional<User> findById(int id) { return Optional.empty(); }
    public void deleteById(int id) {}
}

class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) { super(message); }
}

class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) { super(message); }
}

// Service under test
class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User findUserById(int userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
    }

    public void deleteUser(int userId, String currentUserRole) {
        if (!"ADMIN".equalsIgnoreCase(currentUserRole)) {
            throw new AccessDeniedException("Only admins can delete users.");
        }
        // Example real deletion call (uncomment when implemented)
        // userRepository.deleteById(userId);
    }
}

@ExtendWith(MockitoExtension.class)
class ExceptionTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Nested
    @DisplayName("findUserById")
    class FindUserByIdTests {

        @Test
        @DisplayName("throws ResourceNotFoundException when user is absent")
        void throwsResourceNotFoundException() {
            // Arrange
            int userId = 99;
            when(userRepository.findById(userId)).thenReturn(Optional.empty());

            // Act & Assert
            ResourceNotFoundException ex = assertThrows(
                    ResourceNotFoundException.class,
                    () -> userService.findUserById(userId)
            );
            assertEquals("User not found with ID: 99", ex.getMessage());

            // Verify
            verify(userRepository, times(1)).findById(userId);
            verifyNoMoreInteractions(userRepository);
        }

        @Test
        @DisplayName("returns user when present")
        void returnsUserWhenPresent() {
            // Arrange
            int userId = 1;
            User user = new User();
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));

            // Act
            User result = userService.findUserById(userId);

            // Assert
            assertSame(user, result);
            verify(userRepository).findById(userId);
            verifyNoMoreInteractions(userRepository);
        }
    }

    @Nested
    @DisplayName("deleteUser")
    class DeleteUserTests {

        @Test
        @DisplayName("throws AccessDeniedException for non-admin role")
        void throwsAccessDeniedForNonAdmin() {
            // Arrange
            String userRole = "PATIENT";
            int userIdToDelete = 1;

            // Act & Assert
            AccessDeniedException ex = assertThrows(
                    AccessDeniedException.class,
                    () -> userService.deleteUser(userIdToDelete, userRole)
            );
            assertEquals("Only admins can delete users.", ex.getMessage());

            // Verify there were no repository interactions
            verifyNoInteractions(userRepository);
        }

        @Test
        @DisplayName("does not throw for ADMIN role (and would call repo when implemented)")
        void allowsAdmin() {
            // Arrange
            String adminRole = "ADMIN";
            int userId = 10;

            // Act & Assert
            assertDoesNotThrow(() -> userService.deleteUser(userId, adminRole));

            // Once deletion logic is implemented, replace the above line with:
            // verify(userRepository).deleteById(userId);
            // verifyNoMoreInteractions(userRepository);
        }
    }
}
