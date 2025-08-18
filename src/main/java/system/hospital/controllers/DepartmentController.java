package system.hospital.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.services.DepartmentService;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    @Autowired
    private DepartmentService departmentService;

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

    @GetMapping
    public ResponseEntity<ApiResponse<List<DepartmentResponseDTO>>> getAllDepartments() {
        List<DepartmentResponseDTO> dtoList = departmentService.getAllDepartments();
        return ResponseEntity.ok(new ApiResponse<>(200, "Departments retrieved successfully", dtoList));
    }

    @GetMapping("/{departmentId}")
    public ResponseEntity<ApiResponse<DepartmentResponseDTO>> getDepartmentById(@PathVariable int departmentId) {
        DepartmentResponseDTO dto = departmentService.getDepartmentById(departmentId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Department retrieved successfully", dto));
    }

    @DeleteMapping("/{departmentId}/delete")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable int departmentId) {
        departmentService.deleteDepartmentById(departmentId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Department deleted successfully", null));
    }
}
