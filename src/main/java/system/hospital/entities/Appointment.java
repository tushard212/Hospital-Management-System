package system.hospital.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "appointments")
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "appointment_id")
    private int appointmentId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id") // Can be null initially
    private Doctor doctor;
    @Column(name = "appointment_date_time", nullable = false)
    private LocalDateTime appointmentDateTime;
    @Column(name = "status", nullable = false, length = 20)
    private String status = "Pending";
    @Column(name = "reason_for_visit", columnDefinition = "TEXT")
    private String reasonForVisit;
    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;
    @Column(name = "reschedule_count")
    private Integer rescheduleCount = 0;
// Getters and Setters
//...
}
