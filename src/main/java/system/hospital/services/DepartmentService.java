package system.hospital.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.DepartmentDTO;
import system.hospital.entities.HospitalDepartment;
import system.hospital.exceptions.ResourceNotFoundException;
import system.hospital.repositories.HospitalDepartmentRepository;

import java.util.List;

@Service
public class DepartmentService {
    @Autowired
    public HospitalDepartmentRepository hospitalDepartmentRepository;
    public List<DepartmentDTO> getAllDepartments() {
        List<HospitalDepartment> departments = hospitalDepartmentRepository.findAll();
        if (departments.isEmpty()) {
            throw new ResourceNotFoundException("No departments found in the system.");
        }
        return departments.stream()
                .map(d -> new DepartmentDTO(d.getDepartmentName(), d.getDescription(),d.getServicesOffered()))
                .toList();
    }
}
