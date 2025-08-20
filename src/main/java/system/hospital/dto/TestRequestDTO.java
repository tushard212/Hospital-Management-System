package system.hospital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestRequestDTO {
    @NotNull(message = "Medical Record ID is required")
    private int recordId;
    @NotNull(message = "Test Type ID is required")
    private int testTypeId;
    private String clinicalNotes;
}

