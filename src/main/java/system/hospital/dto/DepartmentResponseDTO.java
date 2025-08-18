package system.hospital.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DepartmentResponseDTO {
    private String departmentName;
    private String description;
    private String servicesOffered;
    //how many doctors and lab-tech's are present in specific department
    private int countDoctors;
    private int countLabTech;
}
