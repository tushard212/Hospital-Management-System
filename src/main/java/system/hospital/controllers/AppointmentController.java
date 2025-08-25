package system.hospital.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import system.hospital.dto.*;
import system.hospital.exceptions.ResourceNotFoundException;
import system.hospital.services.AppointmentService;

import java.util.Date;
import java.util.List;

@Tag(name = "Appointment", description = "Operations related to patient appointment, approval,update")
@RestController
@RequestMapping("/api/appointments")
@SecurityRequirement(name = "basicAuth")
public class AppointmentController {
    @Autowired
    private AppointmentService appointmentService;

    @Operation(
            summary = "Book an appointment",
            description = "Allows ADMIN and PATIENT roles to book an appointment.",
            tags = { "Appointment" }
    )
    @PostMapping("/book")
    @PreAuthorize("hasAnyRole('ADMIN','PATIENT')")
    public ResponseEntity<ApiResponse<AppointmentResponseDTO>> bookAppointment(@Valid @RequestBody AppointmentRequestDTO appointmentDTO) {
        AppointmentResponseDTO savedAppointment = appointmentService.bookAppointment(appointmentDTO);

        ApiResponse<AppointmentResponseDTO> response = new ApiResponse<>(
                201,
                "Appointment added successfully",
                savedAppointment
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Update(Approve,Cancel,Reschedule) an appointment",
            description = "Allows ADMIN and DOCTOR roles to update an appointment.",
            tags = { "Appointment" }
    )
    @PutMapping("/{appointmentId}/update")
    public ResponseEntity<ApiResponse<AllAppointmentResponseDTO>> updateAppointment(@PathVariable int appointmentId,@Valid @RequestBody AppointmentUpdateRequestDTO appointmentDTO) {

        if ("rescheduled".equalsIgnoreCase(appointmentDTO.getStatus()) && appointmentDTO.getAppointmentDateTime() == null) {
            throw new ResourceNotFoundException("Appointment Date and Time is required");
        }
        if ("cancelled".equalsIgnoreCase(appointmentDTO.getStatus()) && appointmentDTO.getCancellationReason() == null) {
            throw new ResourceNotFoundException("Cancellation Reason is required");
        }

        AllAppointmentResponseDTO savedAppointment = appointmentService.updateAppointment(appointmentId,appointmentDTO);

        ApiResponse<AllAppointmentResponseDTO> response = new ApiResponse<>(
                200,
                "Appointment updated successfully",
                savedAppointment
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(
            summary = "View all appointments",
            description = "Allows ADMIN to view all appointments.",
            tags = { "Appointment" }
    )
    @GetMapping
    public ResponseEntity<ApiResponse<List<AllAppointmentResponseDTO>>> getAllAppointments() {
        List<AllAppointmentResponseDTO> dtoList = appointmentService.getAllAppointments();
        return ResponseEntity.ok(new ApiResponse<>(200, "Appointments retrieved successfully", dtoList));
    }

    @Operation(
            summary = "View an appointment",
            description = "Allows ADMIN to view an appointment.",
            tags = { "Appointment" }
    )
    @GetMapping("/{appointmentId}")
    public ResponseEntity<ApiResponse<AllAppointmentResponseDTO>> getAppointmentById(@PathVariable int appointmentId) {
        AllAppointmentResponseDTO dto = appointmentService.getAppointmentById(appointmentId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Appointment retrieved successfully", dto));
    }

    @Operation(
            summary = "View appointments for doctor",
            description = "Allows ADMIN and DOCTOR to view their appointments.",
            tags = { "Appointment" }
    )
    @GetMapping("/schedule")
    public ResponseEntity<ApiResponse<List<AllAppointmentResponseDTO>>> getAppointmentSchedule(@RequestParam int doctorId, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        List<AllAppointmentResponseDTO> dto = appointmentService.getAppointmentSchedule(doctorId,date);
        return ResponseEntity.ok(new ApiResponse<>(200, "Appointments retrieved successfully", dto));
    }

    @Operation(
            summary = "View appointments for patient",
            description = "Allows ADMIN and PATIENT to view their appointments.",
            tags = { "Appointment" }
    )
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<List<AllAppointmentResponseDTO>>> getAppointmentByPatientId(@PathVariable int patientId) {
        List<AllAppointmentResponseDTO> dto = appointmentService.getAppointmentByPatientId(patientId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Appointments retrieved successfully", dto));
    }
}
