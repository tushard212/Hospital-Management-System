package system.hospital.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.services.AppointmentService;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    @Autowired
    private AppointmentService appointmentService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<AppointmentResponseDTO>> bookAppointment(@Valid @RequestBody AppointmentRequestDTO appointmentDTO) {
        AppointmentResponseDTO savedAppointment = appointmentService.bookAppointment(appointmentDTO);

        ApiResponse<AppointmentResponseDTO> response = new ApiResponse<>(
                201,
                "Appointment added successfully",
                savedAppointment
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{appointmentId}/update")
    public ResponseEntity<ApiResponse<AllAppointmentResponseDTO>> updateAppointment(@PathVariable int appointmentId,@Valid @RequestBody AppointmentUpdateRequestDTO appointmentDTO) {
        AllAppointmentResponseDTO savedAppointment = appointmentService.updateAppointment(appointmentId,appointmentDTO);

        ApiResponse<AllAppointmentResponseDTO> response = new ApiResponse<>(
                200,
                "Appointment updated successfully",
                savedAppointment
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AllAppointmentResponseDTO>>> getAllAppointments() {
        List<AllAppointmentResponseDTO> dtoList = appointmentService.getAllAppointments();
        return ResponseEntity.ok(new ApiResponse<>(200, "Appointments retrieved successfully", dtoList));
    }

    @GetMapping("/{appointmentId}")
    public ResponseEntity<ApiResponse<AllAppointmentResponseDTO>> getAppointmentById(@PathVariable int appointmentId) {
        AllAppointmentResponseDTO dto = appointmentService.getAppointmentById(appointmentId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Appointment retrieved successfully", dto));
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<List<AllAppointmentResponseDTO>>> getAppointmentByDoctorId(@PathVariable int doctorId) {
        List<AllAppointmentResponseDTO> dto = appointmentService.getAppointmentByDoctorId(doctorId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Appointments retrieved successfully", dto));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<AllAppointmentResponseDTO>>> getAppointmentByPatientId(@PathVariable int patientId) {
        List<AllAppointmentResponseDTO> dto = appointmentService.getAppointmentByPatientId(patientId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Appointments retrieved successfully", dto));
    }
}
