package system.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestTypeRequestDTO {
    @NotBlank(message = "Test Name is required")
    private String testName;
    @NotBlank(message = "Description is required")
    private String description;
    @NotBlank(message = "Cost is required")
    private BigDecimal cost;
}