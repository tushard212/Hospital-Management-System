package system.hospital.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.entities.TestType;
import system.hospital.services.TestTypeService;

import java.util.List;

@RestController
@RequestMapping("/api/test-types")
public class TestTypeController {

    @Autowired
    private TestTypeService testTypeService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<TestTypeResponseDTO>> createTestType(@RequestBody TestTypeRequestDTO dto) {
        TestTypeResponseDTO testType=testTypeService.createTestType(dto);
        ApiResponse<TestTypeResponseDTO> response = new ApiResponse<>(
                201,
                "Test Type added successfully",
                testType
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TestTypeResponseDTO>> getTestTypeById(@PathVariable int id) {
        TestTypeResponseDTO testTypeResponseDTO=testTypeService.getTestTypeById(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Type retrieved successfully", testTypeResponseDTO));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TestTypeResponseDTO>>> getAllTestTypes() {
        List<TestTypeResponseDTO> testTypeResponseDTO=testTypeService.getAllTestTypes();
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Types retrieved successfully", testTypeResponseDTO));
    }

    @PutMapping("/{id}/update")
    public ResponseEntity<ApiResponse<TestTypeResponseDTO>> updateTestType(@PathVariable int id, @RequestBody TestTypeRequestDTO dto) {
        TestTypeResponseDTO savedTest = testTypeService.updateTestType(id,dto);

        ApiResponse<TestTypeResponseDTO> response = new ApiResponse<>(
                200,
                "Test Type updated successfully",
                savedTest
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}/delete")
    public ResponseEntity<ApiResponse<Void>> deleteTestType(@PathVariable int id) {
        testTypeService.deleteTestType(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Type deleted successfully", null));
    }
}