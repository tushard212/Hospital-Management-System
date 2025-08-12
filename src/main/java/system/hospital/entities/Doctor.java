package system.hospital.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "doctors")
public class Doctor extends User {
    @Id
    @Column(name = "doctor_id")
    private int doctorId;
    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private User user;
    @Column(name = "specialization", length = 100)
    private String specialization;
    @Column(name = "license_number", unique = true, nullable = false,
            length = 50)
    private String licenseNumber;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private HospitalDepartment department;
    @Column(name = "approval_status", nullable = false, length = 20)
    private String approvalStatus = "Pending";
}
