package system.hospital.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "hospital_departments")
public class HospitalDepartment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "department_id")
    private int departmentId;
    @Column(name = "department_name", unique = true, nullable = false,
            length = 100)
    private String departmentName;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    @Column(name = "services_offered", columnDefinition = "TEXT")
    private String servicesOffered;
}

