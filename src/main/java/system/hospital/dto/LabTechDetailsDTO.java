package system.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LabTechDetailsDTO {
    private int labTechId;
    private String fullName;
    private String phoneNumber;
    private String email;
}
