package system.hospital.entities;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "patients")
public class Patient extends User {
    @Id
    @Column(name = "patient_id")
    private int patientId;
    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private User user;
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;
    @Column(name = "gender", length = 10)
    private String gender;
    @Column(name = "address", length = 255)
    private String address;
    @Column(name = "medical_history_summary", columnDefinition = "TEXT")
    private String medicalHistorySummary;
    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;
}

