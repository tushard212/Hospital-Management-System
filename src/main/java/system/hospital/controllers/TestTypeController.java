package system.hospital.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.entities.TestType;
import system.hospital.services.TestTypeService;

import java.util.List;

@Tag(name = "Test Type Management", description = "Operations related to managing test types in the hospital system")
@RestController
@RequestMapping("/api/test-types")
public class TestTypeController {

    @Autowired
    private TestTypeService testTypeService;

    @Operation(summary = "Add a new test type", description = "Creates a new test type in the system")

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<TestTypeResponseDTO>> createTestType(@Valid @RequestBody TestTypeRequestDTO dto) {
        TestTypeResponseDTO testType = testTypeService.createTestType(dto);
        ApiResponse<TestTypeResponseDTO> response = new ApiResponse<>(
                201,
                "Test Type added successfully",
                testType
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get test type by ID", description = "Retrieves a test type using its unique ID")

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TestTypeResponseDTO>> getTestTypeById(@PathVariable int id) {
        TestTypeResponseDTO testTypeResponseDTO = testTypeService.getTestTypeById(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Type retrieved successfully", testTypeResponseDTO));
    }

    @Operation(summary = "Get all test types", description = "Retrieves a list of all available test types")
    @GetMapping
    public ResponseEntity<ApiResponse<List<TestTypeResponseDTO>>> getAllTestTypes() {
        List<TestTypeResponseDTO> testTypeResponseDTO = testTypeService.getAllTestTypes();
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Types retrieved successfully", testTypeResponseDTO));
    }

    @Operation(summary = "Update test type", description = "Updates an existing test type using its ID")
    @PutMapping("/{id}/update")
    public ResponseEntity<ApiResponse<TestTypeResponseDTO>> updateTestType(@PathVariable int id,@Valid @RequestBody TestTypeRequestDTO dto) {
        TestTypeResponseDTO savedTest = testTypeService.updateTestType(id, dto);

        ApiResponse<TestTypeResponseDTO> response = new ApiResponse<>(
                200,
                "Test Type updated successfully",
                savedTest
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Delete test type", description = "Deletes a test type using its ID")
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<ApiResponse<Void>> deleteTestType(@PathVariable int id) {
        testTypeService.deleteTestType(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Test Type deleted successfully", null));
    }
}