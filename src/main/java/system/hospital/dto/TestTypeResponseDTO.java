package system.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TestTypeResponseDTO {
    private int testTypeId;
    private String testName;
    private String description;
    private BigDecimal cost;
}