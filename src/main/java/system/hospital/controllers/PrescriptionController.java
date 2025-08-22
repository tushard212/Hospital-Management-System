package system.hospital.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.services.MedicalRecordService;
import system.hospital.services.PrescriptionService;

import java.util.List;

@Tag(name = "Prescription Management", description = "Operations for managing patient prescriptions")

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {
    @Autowired
    private PrescriptionService prescriptionService;

    @Operation(summary = "Add prescriptions", description = "Adds a list of prescriptions to a medical record")

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<List<PrescriptionResponseDTO>>> createRecord(@Valid @RequestBody List<PrescriptionRequestDTO> dto) {
        List<PrescriptionResponseDTO> savedPrescriptions = prescriptionService.addPrescriptions(dto);

        ApiResponse<List<PrescriptionResponseDTO>> response = new ApiResponse<>(
                201,
                "Medical Record added successfully",
                savedPrescriptions
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Update prescriptions", description = "Updates a list of prescriptions")

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<List<PrescriptionResponseDTO>>> updatePrescription(@Valid @RequestBody List<PrescriptionRequestDTO> prescriptionDTO) {
        List<PrescriptionResponseDTO> savedPrescriptions = prescriptionService.updatePrescription(prescriptionDTO);

        ApiResponse<List<PrescriptionResponseDTO>> response = new ApiResponse<>(
                200,
                "Prescriptions updated successfully",
                savedPrescriptions
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(summary = "Get all prescriptions", description = "Retrieves all prescriptions from the system")

    @GetMapping
    public ResponseEntity<ApiResponse<List<PrescriptionResponseDTO>>> getAllPrescriptions() {
        List<PrescriptionResponseDTO> dtoList = prescriptionService.getAllPrescriptions();
        return ResponseEntity.ok(new ApiResponse<>(200, "Prescriptions retrieved successfully", dtoList));
    }

    @Operation(summary = "Get prescription by ID", description = "Retrieves a specific prescription using its ID")

    @GetMapping("/{prescriptionId}")
    public ResponseEntity<ApiResponse<PrescriptionResponseDTO>> getPrescription(@PathVariable int prescriptionId) {
        PrescriptionResponseDTO dto = prescriptionService.getPrescriptionById(prescriptionId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Prescription retrieved successfully", dto));
    }

    @Operation(summary = "Delete prescription", description = "Deletes a prescription using its ID")

    @DeleteMapping("/{prescriptionId}/delete")
    public ResponseEntity<ApiResponse<Void>> deletePrescription(@PathVariable int prescriptionId) {
        prescriptionService.deletePrescription(prescriptionId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Prescription deleted successfully",null));
    }

    @Operation(summary = "Get prescriptions by patient ID", description = "Retrieves all prescriptions for a specific patient")

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<PrescriptionResponseDTO>>> getAllPrescriptionsByPatientId(@PathVariable int patientId) {
        List<PrescriptionResponseDTO> dtoList = prescriptionService.getAllPrescriptionsByPatientId(patientId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Prescriptions for patient retrieved successfully", dtoList));
    }
}
