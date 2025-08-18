package system.hospital.controllers;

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
    public ResponseEntity<ApiResponse<AppointmentResponseDTO>> createDepartment(@RequestBody AppointmentRequestDTO appointmentDTO) {
        AppointmentResponseDTO savedAppointment = appointmentService.addAppointment(appointmentDTO);

        ApiResponse<AppointmentResponseDTO> response = new ApiResponse<>(
                201,
                "Appointment added successfully",
                savedAppointment
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AllAppointmentResponseDTO>>> getAllDepartments() {
        List<AllAppointmentResponseDTO> dtoList = appointmentService.getAllAppointments();
        return ResponseEntity.ok(new ApiResponse<>(200, "Appointments retrieved successfully", dtoList));
    }

}
