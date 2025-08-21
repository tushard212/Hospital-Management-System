package system.hospital.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import system.hospital.entities.User;
import system.hospital.repositories.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

// @ExtendWith is crucial for JUnit 5 to enable Mockito annotations
@ExtendWith(MockitoExtension.class)
public class UserRepositoryTest {

    // @Mock creates a mock instance of UserRepository.
    // It's a simulated "copy" that we can control and verify interactions with.
    @Mock
    private UserRepository userRepository;

    private User patientUser;
    private User adminUser;
    private User doctorUser;

    @BeforeEach
    void setUp() {
        // Initialize mock User entities for testing
        patientUser = new User();
        patientUser.setUsername("testpatient");
        patientUser.setUserType("Patient");
        patientUser.setEmail("patient@example.com");

        adminUser = new User();
        adminUser.setUsername("testadmin");
        adminUser.setUserType("Admin");
        adminUser.setEmail("admin@example.com");

        doctorUser = new User();
        doctorUser.setUsername("testdoctor");
        doctorUser.setUserType("Doctor");
        doctorUser.setEmail("doctor@example.com");
    }

    @Test
    void testFindByUsername() {
        // Test case 1: User exists
        when(userRepository.findByUsername("testpatient")).thenReturn(Optional.of(patientUser));

        Optional<User> foundPatient = userRepository.findByUsername("testpatient");

        assertTrue(foundPatient.isPresent());
        assertEquals("Patient", foundPatient.get().getUserType());
        verify(userRepository, times(1)).findByUsername("testpatient");

        // Test case 2: User does not exist
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        Optional<User> notFoundUser = userRepository.findByUsername("nonexistent");

        assertFalse(notFoundUser.isPresent());
        verify(userRepository, times(1)).findByUsername("nonexistent");
    }

    @Test
    void testExistsByUsername() {
        // Test case 1: User exists
        when(userRepository.existsByUsername("testadmin")).thenReturn(true);
        boolean existsAdmin = userRepository.existsByUsername("testadmin");
        assertTrue(existsAdmin);
        verify(userRepository, times(1)).existsByUsername("testadmin");

        // Test case 2: User does not exist
        when(userRepository.existsByUsername("nonexistent")).thenReturn(false);
        boolean existsNonexistent = userRepository.existsByUsername("nonexistent");
        assertFalse(existsNonexistent);
        verify(userRepository, times(1)).existsByUsername("nonexistent");
    }

    @Test
    void testFindByEmail() {
        // Mock the behavior of findByEmail to return an Optional containing the doctorUser
        when(userRepository.findByEmail("doctor@example.com")).thenReturn(Optional.of(doctorUser));

        Optional<User> foundDoctor = userRepository.findByEmail("doctor@example.com");

        assertTrue(foundDoctor.isPresent());
        assertEquals("testdoctor", foundDoctor.get().getUsername());
        verify(userRepository, times(1)).findByEmail("doctor@example.com");
    }

    @Test
    void testFindAllByUserTypeIgnoreCase() {
        // Mock the repository to return a list of users when queried for "patient"
        when(userRepository.findAllByUserTypeIgnoreCase("patient")).thenReturn(List.of(patientUser));
        when(userRepository.findAllByUserTypeIgnoreCase("admin")).thenReturn(List.of(adminUser));

        List<User> patients = userRepository.findAllByUserTypeIgnoreCase("patient");
        assertEquals(1, patients.size());
        assertEquals("testpatient", patients.get(0).getUsername());
        verify(userRepository, times(1)).findAllByUserTypeIgnoreCase("patient");

        List<User> admins = userRepository.findAllByUserTypeIgnoreCase("admin");
        assertEquals(1, admins.size());
        assertEquals("testadmin", admins.get(0).getUsername());
        verify(userRepository, times(1)).findAllByUserTypeIgnoreCase("admin");
    }

//    @Test
//    void testUserRepositoryWithSpy() {
//        // This is a conceptual example. Spies are generally used when you want
//        // to call real methods on an object while mocking a few others.
//        // For a JPA Repository, this is not a common practice because it
//        // requires a real database connection to run the un-mocked methods.
//        // Here, we demonstrate the syntax.
//        UserRepository userRepositorySpy = spy(userRepository);
//
//        // We can now "do nothing" for a void method, which is a common use case for a spy.
//        doNothing().when(userRepositorySpy).delete(any(User.class));
//
//        // Let's assume the save method is not mocked, so the real method would be called.
//        // Since it's a JPA repository, this would fail without a database.
//        // We'll mock the save method just to make this example run.
//        when(userRepositorySpy.save(any(User.class))).thenReturn(patientUser);
//
//        User savedUser = userRepositorySpy.save(patientUser);
//
//        // Assertions and verifications on the spy
//        assertEquals(patientUser, savedUser);
//        verify(userRepositorySpy, times(1)).save(patientUser);
//    }
}
