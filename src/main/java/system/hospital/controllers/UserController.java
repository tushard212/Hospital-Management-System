package system.hospital.controllers;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.entities.User;
import system.hospital.services.UserService;

import java.util.List;
@Tag(name = "User Management", description = "Operations related to user registration, update")
@RestController
@RequestMapping("/api/users")
@SecurityRequirement(name = "basicAuth")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Operation(
            summary = "Register a new user",
            description = "Allows ADMIN, DOCTOR, PATIENT, and LABTECH roles to register a new user",
            tags = { "User Management" }
    )

    @PostMapping("/register")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT', 'LABTECH')")
    public ResponseEntity<ApiResponse<UserResponseDTO>> registerUser(@Valid @RequestBody UserRegistrationDTO userDTO) {
        UserResponseDTO savedUser = userService.registerUser(userDTO);

        ApiResponse<UserResponseDTO> response = new ApiResponse<>(
                201,
                "User registered successfully",
                savedUser
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @Operation(
            summary = "Update user details",
            description = "Allows authorized roles to update user information by user ID",
            tags = { "User Management" }
    )

    @PutMapping("/{userId}/update")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT', 'LABTECH')")
    public ResponseEntity<ApiResponse<UserResponseDTO>> updateUser(@PathVariable int userId,@Valid @RequestBody UserUpdateDTO userDTO) {
        UserResponseDTO savedUser = userService.updateUser(userId,userDTO);

        ApiResponse<UserResponseDTO> response = new ApiResponse<>(
                200,
                "User updated successfully",
                savedUser
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(
            summary = "Get user by ID",
            description = "Retrieves user details by user ID. Only accessible by ADMIN role.",
            tags = { "User Management" }
    )

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUser(@PathVariable int userId) {
        UserResponseDTO user = userService.getUserById(userId);
        return ResponseEntity.ok(new ApiResponse<>(200, "User retrieved successfully", user));
    }
    @Operation(
            summary = "Get user by UserName",
            description = "Retrieves user details by user name. Only accessible by ADMIN role.",
            tags = { "User Management" }
    )
    @GetMapping("/by-username")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserByUsername(@RequestParam String username) {
        UserResponseDTO user = userService.getUserByUsername(username);
        return ResponseEntity.ok(new ApiResponse<>(200, "User retrieved successfully", user));
    }
    @Operation(
            summary = "Get user by email",
            description = "Retrieves user details by user email. Only accessible by ADMIN role.",
            tags = { "User Management" })
    @GetMapping("/by-email")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserByEmail(@RequestParam String email) {
        UserResponseDTO user = userService.getUserByEmail(email);
        return ResponseEntity.ok(new ApiResponse<>(200, "User retrieved successfully", user));
    }
    @Operation(
            summary = "Get all user ",
            description = "Retrieves  details of users. Only accessible by ADMIN role.",
            tags = { "User Management" }
    )
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllUsers() {
        List<UserResponseDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(new ApiResponse<>(200, "All users retrieved successfully", users));
    }
    @Operation(
            summary = "delete  user by ID",
            description = "delete user  by user ID. Only accessible by ADMIN role.",
            tags = { "User Management" }
    )
    @DeleteMapping("/{userId}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable int userId) {
        userService.deleteUserById(userId);
        return ResponseEntity.ok(new ApiResponse<>(200, "User deleted successfully", null));
    }
    @Operation(
            summary = "Get all doctors",
            description = "Retrieves all doctors  details . Only accessible by ADMIN role.",
            tags = { "User Management" }
    )
    @GetMapping("/doctors")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllDoctors() {
        List<UserResponseDTO> doctors = userService.getAllDoctors();
        return ResponseEntity.ok(new ApiResponse<>(200, "All Doctors retrieved successfully", doctors));
    }
    @Operation(
            summary = "Get all patients",
            description = "Retrieves all patients  details . Only accessible by ADMIN role.",
            tags = { "User Management" }
    )
    @GetMapping("/patients")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllPatients() {
        List<UserResponseDTO> doctors = userService.getAllPatients();
        return ResponseEntity.ok(new ApiResponse<>(200, "All Patients retrieved successfully", doctors));
    }
    @Operation(
            summary = "Get all lab_tech",
            description = "Retrieves all lab_tech  details . Only accessible by ADMIN role.",
            tags = { "User Management" }
    )
    @GetMapping("/labtech")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllLabTech() {
        List<UserResponseDTO> doctors = userService.getAllLabTech();
        return ResponseEntity.ok(new ApiResponse<>(200, "All Lab Technicians retrieved successfully", doctors));
    }

    @Operation(
            summary = "Get all admin",
            description = "Retrieves all admin  details . Only accessible by ADMIN role.",
            tags = { "User Management" }
    )
    @GetMapping("/admins")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllAdmins() {
        List<UserResponseDTO> doctors = userService.getAllAdmins();
        return ResponseEntity.ok(new ApiResponse<>(200, "All Admins retrieved successfully", doctors));
    }
}

