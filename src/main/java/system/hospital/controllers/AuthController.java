package system.hospital.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.services.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        boolean isValid = userService.validateUserCredentials(
                loginRequest.getUsername(),
                loginRequest.getPassword()
        );

        if (isValid) {
            return ResponseEntity.ok(new LoginResponseDTO(true, "Login successful"));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new LoginResponseDTO(false, "Invalid username or password"));
        }
    }

    @PutMapping("/{userId}/approve")
    public ResponseEntity<ApiResponse<UserResponseDTO>> approve(@PathVariable int userId) {
        UserResponseDTO user = userService.approveRequest(userId);
        return ResponseEntity.ok(new ApiResponse<>(200, "User approved successfully", user));
    }

    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse<UserResponseDTO>> changePassword(@RequestBody ChangePasswordDTO changePasswordDTO) {
        UserResponseDTO user = userService.changePassword(changePasswordDTO);
        return ResponseEntity.ok(new ApiResponse<>(200, "Password changed successfully", user));
    }
}