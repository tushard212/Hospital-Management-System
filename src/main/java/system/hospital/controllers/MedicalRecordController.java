package system.hospital.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.services.AppointmentService;
import system.hospital.services.MedicalRecordService;

import java.util.List;

@Tag(name = "Medical Record Management", description = "Operations for creating, updating, retrieving, and deleting medical records")

@RestController
@RequestMapping("/api/records")
public class MedicalRecordController {
    @Autowired
    private MedicalRecordService medicalRecordService;

    @Operation(summary = "Add a medical record", description = "Creates a new medical record for a patient")

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<MedicalRecordResponseDTO>> createRecord(@Valid @RequestBody MedicalRecordEntryDTO recordEntryDTO) {
        MedicalRecordResponseDTO savedRecord = medicalRecordService.createMedicalRecord(recordEntryDTO);

        ApiResponse<MedicalRecordResponseDTO> response = new ApiResponse<>(
                201,
                "Medical Record added successfully",
                savedRecord
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Update a medical record", description = "Updates an existing medical record by its ID")

    @PutMapping("/{recordId}/update")
    public ResponseEntity<ApiResponse<MedicalRecordResponseDTO>> updateRecord(@PathVariable int recordId, @Valid @RequestBody MedicalRecordUpdateDTO recordDTO) {
        MedicalRecordResponseDTO savedRecord = medicalRecordService.updateMedicalRecord(recordId,recordDTO);

        ApiResponse<MedicalRecordResponseDTO> response = new ApiResponse<>(
                200,
                "Medical Record updated successfully",
                savedRecord
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get all medical records", description = "Retrieves all medical records from the system")

    @GetMapping
    public ResponseEntity<ApiResponse<List<MedicalRecordResponseDTO>>> getAllMedicalRecords() {
        List<MedicalRecordResponseDTO> dtoList = medicalRecordService.getAllMedicalRecords();
        return ResponseEntity.ok(new ApiResponse<>(200, "Medical Records retrieved successfully", dtoList));
    }

    @Operation(summary = "Get medical record by ID", description = "Retrieves a specific medical record using its ID")

    @GetMapping("/{recordId}")
    public ResponseEntity<ApiResponse<MedicalRecordResponseDTO>> getMedicalRecord(@PathVariable int recordId) {
        MedicalRecordResponseDTO dto = medicalRecordService.getMedicalRecord(recordId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Medical Record retrieved successfully", dto));
    }

    @Operation(summary = "Delete a medical record", description = "Deletes a medical record using its ID")

    @DeleteMapping("/{recordId}/delete")
    public ResponseEntity<ApiResponse<Void>> deleteMedicalRecord(@PathVariable int recordId) {
        medicalRecordService.deleteMedicalRecord(recordId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Medical Record deleted successfully",null));
    }

    @Operation(summary = "Get medical records by doctor ID", description = "Retrieves all medical records created by a specific doctor")

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<List<MedicalRecordResponseDTO>>> getAllMedicalRecordsByDoctorId(@PathVariable int doctorId ) {
        List<MedicalRecordResponseDTO> dtoList = medicalRecordService.getAllMedicalRecordsByDoctorId(doctorId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Medical Records retrieved successfully", dtoList));
    }
}
