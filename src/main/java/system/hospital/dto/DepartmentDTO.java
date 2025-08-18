package system.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentDTO {
    private int adminId;
    private String userType;
    @NotBlank(message = "Department Name is required")
    private String departmentName;
    @NotBlank(message = "Description is required")
    private String description;
    @NotBlank(message = "Services are required")
    private String servicesOffered;
}
