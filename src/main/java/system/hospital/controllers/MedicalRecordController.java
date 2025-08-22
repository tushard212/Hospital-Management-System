package system.hospital.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.services.AppointmentService;
import system.hospital.services.MedicalRecordService;

import java.util.List;

@RestController
@RequestMapping("/api/records")
public class MedicalRecordController {
    @Autowired
    private MedicalRecordService medicalRecordService;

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

    @GetMapping
    public ResponseEntity<ApiResponse<List<MedicalRecordResponseDTO>>> getAllMedicalRecords() {
        List<MedicalRecordResponseDTO> dtoList = medicalRecordService.getAllMedicalRecords();
        return ResponseEntity.ok(new ApiResponse<>(200, "Medical Records retrieved successfully", dtoList));
    }

    @GetMapping("/{recordId}")
    public ResponseEntity<ApiResponse<MedicalRecordResponseDTO>> getMedicalRecord(@PathVariable int recordId) {
        MedicalRecordResponseDTO dto = medicalRecordService.getMedicalRecord(recordId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Medical Record retrieved successfully", dto));
    }

    @DeleteMapping("/{recordId}/delete")
    public ResponseEntity<ApiResponse<Void>> deleteMedicalRecord(@PathVariable int recordId) {
        medicalRecordService.deleteMedicalRecord(recordId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Medical Record deleted successfully",null));
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<List<MedicalRecordResponseDTO>>> getAllMedicalRecordsByDoctorId(@PathVariable int doctorId ) {
        List<MedicalRecordResponseDTO> dtoList = medicalRecordService.getAllMedicalRecordsByDoctorId(doctorId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Medical Records retrieved successfully", dtoList));
    }
}
