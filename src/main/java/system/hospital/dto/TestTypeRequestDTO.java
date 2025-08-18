package system.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestTypeRequestDTO {
    private String testName;
    private String description;
    private BigDecimal cost;
}