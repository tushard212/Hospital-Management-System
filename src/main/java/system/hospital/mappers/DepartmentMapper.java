package system.hospital.mappers;

import system.hospital.dto.DepartmentDTO;
import system.hospital.dto.DepartmentResponseDTO;
import system.hospital.entities.*;

public class DepartmentMapper {
    public static HospitalDepartment toEntity(DepartmentDTO dto) {
        HospitalDepartment hospitalDepartment = new HospitalDepartment();
        hospitalDepartment.setDepartmentName(dto.getDepartmentName());
        hospitalDepartment.setDescription(dto.getDescription());
        hospitalDepartment.setServicesOffered(dto.getServicesOffered());
        return hospitalDepartment;
    }

    public static DepartmentResponseDTO toDto(HospitalDepartment hospitalDepartment, int countDoctors, int countLabTech) {
        DepartmentResponseDTO departmentResponseDTO = new DepartmentResponseDTO();

        departmentResponseDTO.setDepartmentName(hospitalDepartment.getDepartmentName());
        departmentResponseDTO.setDescription(hospitalDepartment.getDescription());
        departmentResponseDTO.setServicesOffered(hospitalDepartment.getServicesOffered());
        departmentResponseDTO.setCountDoctors(countDoctors);
        departmentResponseDTO.setCountLabTech(countLabTech);

        return departmentResponseDTO;
    }
}
