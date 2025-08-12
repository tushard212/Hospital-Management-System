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
@Table(name = "medical_record_entries")
public class MedicalRecordEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_entry_id")
    private int recordEntryId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;
    @Column(name = "entry_date", nullable = false)
    private LocalDateTime entryDate = LocalDateTime.now();
    @Column(name = "diagnosis", columnDefinition = "TEXT")
    private String diagnosis;
    @Column(name = "symptoms", columnDefinition = "TEXT")
    private String symptoms;
    @Column(name = "treatment_plan", columnDefinition = "TEXT")
    private String treatmentPlan;
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    @Column(name = "record_type", nullable = false, length = 50)
    private String recordType;
// Getters and Setters
//...
}
