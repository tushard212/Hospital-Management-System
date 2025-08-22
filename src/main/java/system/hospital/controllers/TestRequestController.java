package system.hospital.controllers;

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

@RestController
@RequestMapping("/api/test-requests")
public class TestRequestController {
    @Autowired
    private TestRequestService testRequestService;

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

    @GetMapping
    public ResponseEntity<ApiResponse<List<TestRequestResponseDTO>>> getAllTestRequests() {
        List<TestRequestResponseDTO> dtoList = testRequestService.getAllTestRequests();
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Requests retrieved successfully", dtoList));
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<List<TestRequestResponseDTO>>> getAllTestRequestsForDoctor(@PathVariable int doctorId) {
        List<TestRequestResponseDTO> dtoList = testRequestService.getAllTestRequestsByDoctorId(doctorId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Requests for doctor retrieved successfully", dtoList));
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<ApiResponse<TestRequestResponseDTO>> getTestRequest(@PathVariable int requestId) {
        TestRequestResponseDTO dto = testRequestService.getTestRequestById(requestId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Request retrieved successfully", dto));
    }

    @DeleteMapping("/{requestId}/delete")
    public ResponseEntity<ApiResponse<Void>> deleteTestRequest(@PathVariable int requestId) {
        testRequestService.deleteTestRequest(requestId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Request deleted successfully", null));
    }
}
