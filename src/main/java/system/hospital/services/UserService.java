package system.hospital.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import system.hospital.dto.UserRegistrationDTO;
import system.hospital.dto.UserResponseDTO;
import system.hospital.entities.*;
import system.hospital.exceptions.ResourceAlreadyExistsException;
import system.hospital.exceptions.ResourceNotFoundException;
import system.hospital.mappers.UserMapper;
import system.hospital.repositories.*;
import system.hospital.utility.Utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private LabTechnicianRepository labTechRepository;

    @Autowired
    private HospitalDepartmentRepository hospitalDepartmentRepository;

    // Register a new user
    public UserResponseDTO registerUser(UserRegistrationDTO dto) throws IllegalArgumentException {

        // Validate unique username
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new ResourceAlreadyExistsException("User with username: "+dto.getUsername()+" already exists.");
        }

        // Validate unique email
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ResourceAlreadyExistsException("User with username: "+dto.getEmail()+" already exists.");
        }

        // Generate password salt and hash
        String salt = Utils.generateSalt();
        String newPassword = salt + dto.getPassword();
        String hashedPassword = Utils.generateHash(newPassword);

        // Map DTO to User entity
        User userToSave = UserMapper.toEntity(dto,salt, hashedPassword);

        User savedUser = userRepository.save(userToSave);

        Admin savedAdmin = new Admin();
        Doctor savedDoctor = new Doctor();
        LabTechnician savedLabTech = new LabTechnician();

        String normalizedType = savedUser.getUserType().toLowerCase().replaceAll("\\s+", "");

        if ("admin".equalsIgnoreCase(savedUser.getUserType())) {
            Admin admin = new Admin();
            admin.setUser(savedUser);
            admin.setProfileDetails("Default admin profile"); // You can customize this
            savedAdmin=adminRepository.save(admin);
        }
        else if("doctor".equalsIgnoreCase(savedUser.getUserType())) {
            Doctor doctor = new Doctor();
            doctor.setUser(savedUser);
            doctor.setSpecialization(dto.getSpecialization());
            doctor.setLicenseNumber(dto.getLicenseNumber());

            // Check and assign department
            List<HospitalDepartment> departments = hospitalDepartmentRepository.findAll();
            HospitalDepartment matchedDepartment = departments.stream()
                    .filter(d -> d.getDepartmentName().equalsIgnoreCase(dto.getDepartmentName()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Department '" + dto.getDepartmentName() + "' not found in the system."
                    ));

            doctor.setDepartment(matchedDepartment);
            savedDoctor=doctorRepository.save(doctor);
        }
        else if(normalizedType.contains("labtech") || normalizedType.contains("labtechnician")) {
            LabTechnician labTech = new LabTechnician();
            labTech.setUser(savedUser);
            savedLabTech=labTechRepository.save(labTech);
        }

        // Return saved user converted to DTO
        return UserMapper.toDto(savedUser,savedDoctor,savedAdmin,savedLabTech);
    }


    // ✅ Get a single user by ID
    public User getUserById(int userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found with ID: " + userId));
    }

    // ✅ Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ✅ Delete a user by ID
    public void deleteUserById(int userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("Cannot delete. User not found with ID: " + userId));
        userRepository.delete(user);
    }
    public boolean validateUserCredentials(String username, String rawPassword) {
        Optional<User> optionalUser = userRepository.findByUsername(username);

        if (!optionalUser.isPresent()) {
            return false;
        }

        User user = optionalUser.get();

        if (!user.getIsActive()) {
            return false;
        }

        String storedSalt = user.getPasswordSalt(); // Use the stored salt
        String storedHash = user.getPasswordHash();
        String newPassword= storedSalt+rawPassword ;
        String inputHash = Utils.generateHash(newPassword);

        return storedHash.equals(inputHash);
    }


}
