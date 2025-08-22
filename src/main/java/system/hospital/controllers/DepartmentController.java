package system.hospital.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.services.DepartmentService;

import java.util.List;

@Tag(name = "Department Management", description = "Operations for creating, updating, retrieving, and deleting hospital departments")

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    @Autowired
    private DepartmentService departmentService;

    @Operation(summary = "Add a new department", description = "Creates a new department in the hospital system")

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<DepartmentCreateResponseDTO>> createDepartment(@Valid @RequestBody DepartmentDTO departmentDTO) {
        DepartmentCreateResponseDTO savedDepartment = departmentService.addDepartment(departmentDTO);

        ApiResponse<DepartmentCreateResponseDTO> response = new ApiResponse<>(
                201,
                "Department added successfully",
                savedDepartment
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Update department details", description = "Updates an existing department using its ID")

    @PutMapping("/{departmentId}/update")
    public ResponseEntity<ApiResponse<DepartmentCreateResponseDTO>> updateDepartment(@PathVariable int departmentId,@Valid @RequestBody DepartmentDTO departmentDTO) {
        DepartmentCreateResponseDTO savedDepartment = departmentService.updateDepartment(departmentId, departmentDTO);

        ApiResponse<DepartmentCreateResponseDTO> response = new ApiResponse<>(
                200,
                "Department updated successfully",
                savedDepartment
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Get all departments", description = "Retrieves a list of all departments in the hospital")

    @GetMapping
    public ResponseEntity<ApiResponse<List<DepartmentResponseDTO>>> getAllDepartments() {
        List<DepartmentResponseDTO> dtoList = departmentService.getAllDepartments();
        return ResponseEntity.ok(new ApiResponse<>(200, "Departments retrieved successfully", dtoList));
    }

    @Operation(summary = "Get department by ID", description = "Retrieves details of a specific department using its ID")

    @GetMapping("/{departmentId}")
    public ResponseEntity<ApiResponse<DepartmentResponseDTO>> getDepartmentById(@PathVariable int departmentId) {
        DepartmentResponseDTO dto = departmentService.getDepartmentById(departmentId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Department retrieved successfully", dto));
    }

    @Operation(summary = "Delete a department", description = "Deletes a department using its ID")

    @DeleteMapping("/{departmentId}/delete")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable int departmentId) {
        departmentService.deleteDepartmentById(departmentId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Department deleted successfully", null));
    }
}
