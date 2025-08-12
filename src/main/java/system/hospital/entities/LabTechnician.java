package system.hospital.entities;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "lab_technicians")
public class LabTechnician extends User {
    @Id
    @Column(name = "lab_tech_id")
    private int labTechId;
    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_tech_id")
    private User user;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private HospitalDepartment department;
    @Column(name = "approval_status", nullable = false, length = 20)
    private String approvalStatus = "Pending";
    @Column(name = "profile_details", columnDefinition = "TEXT")
    private String profileDetails;
}
