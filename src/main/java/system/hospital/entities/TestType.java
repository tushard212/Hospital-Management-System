package system.hospital.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "test_types")
public class TestType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "test_type_id")
    private int testTypeId;
    @Column(name = "test_name", unique = true, nullable = false, length
            = 100)
    private String testName;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    @Column(name = "cost", precision = 10, scale = 2)
    private BigDecimal cost; // Using Double for DECIMAL(10,2)
}