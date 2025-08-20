package system.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TestRequestResponseDTO {
    private MedicalRecordResponseDTO medicalRecordResponseDTO;
    private List<PrescriptionResponseDTO> prescriptionResponseDTO;
    private TestTypeResponseDTO testTypeResponseDTO;
    private String clinicalNotes;
}
