package system.hospital.entities;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
//this is a test comment
//this is second test
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "diagnostic_reports")
public class DiagnosticReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private int reportId;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", unique = true, nullable = false)
    private TestRequest testRequest;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_tech_id", nullable = false)
    private LabTechnician labTechnician;
    @Column(name = "report_date", nullable = false)
    private LocalDateTime reportDate = LocalDateTime.now();
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_type_id", nullable = false)
    private TestType testType; // Redundant FK for convenience
    @Column(name = "results_summary", columnDefinition = "TEXT")
    private String resultsSummary;
    @Column(name = "detailed_results", columnDefinition = "TEXT")
    private String detailedResults;
// Getters and Setters
//...
}