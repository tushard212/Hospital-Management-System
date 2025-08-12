package system.hospital.entities;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor

@Entity
@Table(name = "test_requests")
public class TestRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private int requestId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_type_id", nullable = false)
    private TestType testType;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "record_entry_id") // Can be null
    private MedicalRecordEntry medicalRecordEntry;
    @Column(name = "request_date", nullable = false)
    private LocalDateTime requestDate = LocalDateTime.now();
    @Column(name = "status", nullable = false, length = 20)
    private String status = "Pending";
    @Column(name = "clinical_notes", columnDefinition = "TEXT")
    private String clinicalNotes;
// Getters and Setters
//...
}

