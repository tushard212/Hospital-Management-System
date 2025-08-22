package system.hospital.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.entities.User;
import system.hospital.services.PrescriptionService;
import system.hospital.services.TestRequestService;

import java.util.List;

@Tag(name = "Test Request Management", description = "Operations for creating, updating, assigning, and retrieving test requests")

@RestController
@RequestMapping("/api/test-requests")
public class TestRequestController {
    @Autowired
    private TestRequestService testRequestService;

    @Operation(summary = "Create a new test request", description = "Adds a new test request to the system")

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<TestRequestResponseDTO>> createTestRequest(@Valid @RequestBody TestRequestDTO dto) {
        TestRequestResponseDTO savedTestRequests = testRequestService.addTestRequest(dto);

        ApiResponse<TestRequestResponseDTO> response = new ApiResponse<>(
                201,
                "Test Request added successfully",
                savedTestRequests
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Update a test request", description = "Updates an existing test request by its ID")

    @PutMapping("/{requestId}/update")
    public ResponseEntity<ApiResponse<TestRequestResponseDTO>> updateTestRequest(@PathVariable int requestId,@Valid @RequestBody TestRequestDTO requestDTO) {
        TestRequestResponseDTO savedTestRequests = testRequestService.updateTestRequest(requestId,requestDTO);

        ApiResponse<TestRequestResponseDTO> response = new ApiResponse<>(
                200,
                "Test Request updated successfully",
                savedTestRequests
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Assign a lab technician", description = "Assigns a lab technician to a test request")

    @PutMapping("/{requestId}/assign")
    public ResponseEntity<ApiResponse<UserResponseDTO>> assignTestRequest(@PathVariable int requestId) {
        UserResponseDTO userResponseDTO = testRequestService.assignLabTech(requestId);

        ApiResponse<UserResponseDTO> response = new ApiResponse<>(
                200,
                "Lab Technician assigned successfully.",
                userResponseDTO
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get all test requests", description = "Retrieves all test requests from the system")

    @GetMapping
    public ResponseEntity<ApiResponse<List<TestRequestResponseDTO>>> getAllTestRequests() {
        List<TestRequestResponseDTO> dtoList = testRequestService.getAllTestRequests();
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Requests retrieved successfully", dtoList));
    }

    @Operation(summary = "Get test requests for a doctor", description = "Retrieves all test requests assigned to a specific doctor")

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<List<TestRequestResponseDTO>>> getAllTestRequestsForDoctor(@PathVariable int doctorId) {
        List<TestRequestResponseDTO> dtoList = testRequestService.getAllTestRequestsByDoctorId(doctorId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Requests for doctor retrieved successfully", dtoList));
    }

    @Operation(summary = "Get a test request by ID", description = "Retrieves a specific test request using its ID")

    @GetMapping("/{requestId}")
    public ResponseEntity<ApiResponse<TestRequestResponseDTO>> getTestRequest(@PathVariable int requestId) {
        TestRequestResponseDTO dto = testRequestService.getTestRequestById(requestId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Request retrieved successfully", dto));
    }

    @Operation(summary = "Delete a test request", description = "Deletes a test request using its ID")

    @DeleteMapping("/{requestId}/delete")
    public ResponseEntity<ApiResponse<Void>> deleteTestRequest(@PathVariable int requestId) {
        testRequestService.deleteTestRequest(requestId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Request deleted successfully", null));
    }
}
