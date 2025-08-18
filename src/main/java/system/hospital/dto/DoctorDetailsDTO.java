package system.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoctorDetailsDTO {
    private int doctorId;
    private String fullName;
    private String phoneNumber;
    private String specialization;
}

