package system.hospital.controllers;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.entities.User;
import system.hospital.services.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    // Register User
    @PostMapping("/add")
    public ResponseEntity<ApiResponse<UserResponseDTO>> registerUser(@Valid @RequestBody UserRegistrationDTO userDTO) {
        UserResponseDTO savedUser = userService.registerUser(userDTO);

        ApiResponse<UserResponseDTO> response = new ApiResponse<>(
                201,
                "User registered successfully",
                savedUser
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{userId}/update")
    public ResponseEntity<ApiResponse<UserResponseDTO>> updateUser(@PathVariable int userId,@Valid @RequestBody UserRegistrationDTO userDTO) {
        UserResponseDTO savedUser = userService.updateUser(userId,userDTO);

        ApiResponse<UserResponseDTO> response = new ApiResponse<>(
                200,
                "User updated successfully",
                savedUser
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUser(@PathVariable int userId) {
        UserResponseDTO user = userService.getUserById(userId);
        return ResponseEntity.ok(new ApiResponse<>(200, "User retrieved successfully", user));
    }

    @GetMapping("/by-username")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserByUsername(@RequestParam String username) {
        UserResponseDTO user = userService.getUserByUsername(username);
        return ResponseEntity.ok(new ApiResponse<>(200, "User retrieved successfully", user));
    }

    @GetMapping("/by-email")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserByEmail(@RequestParam String email) {
        UserResponseDTO user = userService.getUserByEmail(email);
        return ResponseEntity.ok(new ApiResponse<>(200, "User retrieved successfully", user));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllUsers() {
        List<UserResponseDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(new ApiResponse<>(200, "All users retrieved successfully", users));
    }

    @DeleteMapping("/{userId}/delete")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable int userId) {
        userService.deleteUserById(userId);
        return ResponseEntity.ok(new ApiResponse<>(200, "User deleted successfully", null));
    }

    @GetMapping("/doctors")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllDoctors() {
        List<UserResponseDTO> doctors = userService.getAllDoctors();
        return ResponseEntity.ok(new ApiResponse<>(200, "All Doctors retrieved successfully", doctors));
    }

    @GetMapping("/patients")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllPatients() {
        List<UserResponseDTO> doctors = userService.getAllPatients();
        return ResponseEntity.ok(new ApiResponse<>(200, "All Patients retrieved successfully", doctors));
    }

    @GetMapping("/labtech")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllLabTech() {
        List<UserResponseDTO> doctors = userService.getAllLabTech();
        return ResponseEntity.ok(new ApiResponse<>(200, "All Lab Technicians retrieved successfully", doctors));
    }

    @GetMapping("/admins")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllAdmins() {
        List<UserResponseDTO> doctors = userService.getAllAdmins();
        return ResponseEntity.ok(new ApiResponse<>(200, "All Admins retrieved successfully", doctors));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logoutUser(HttpServletRequest request) {
        request.getSession().invalidate();

        ApiResponse<Void> response = new ApiResponse<>(
                200,
                "User logged out successfully",
                null
        );

        return ResponseEntity.ok(response);
    }
}

