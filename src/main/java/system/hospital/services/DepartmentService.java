package system.hospital.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.*;
import system.hospital.entities.*;
import system.hospital.exceptions.AccessDeniedException;
import system.hospital.exceptions.ResourceAlreadyExistsException;
import system.hospital.exceptions.ResourceNotFoundException;
import system.hospital.mappers.DepartmentMapper;
import system.hospital.mappers.UserMapper;
import system.hospital.repositories.DoctorRepository;
import system.hospital.repositories.HospitalDepartmentRepository;
import system.hospital.repositories.LabTechnicianRepository;
import system.hospital.utility.Utils;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DepartmentService {
    @Autowired
    public HospitalDepartmentRepository hospitalDepartmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private LabTechnicianRepository labTechnicianRepository;

    public DepartmentCreateResponseDTO addDepartment(DepartmentDTO dto) throws IllegalArgumentException {

        if (hospitalDepartmentRepository.existsByDepartmentName(dto.getDepartmentName())) {
            throw new ResourceAlreadyExistsException("Department with Name: " + dto.getDepartmentName() + " already exists.");
        }

        if (!"admin".equalsIgnoreCase(dto.getUserType())) {
            throw new AccessDeniedException("Access Denied for user: " + dto.getUserType() + ", only admins can add departments.");
        }

        HospitalDepartment hospitalDepartment = DepartmentMapper.toEntity(dto);
        HospitalDepartment department = hospitalDepartmentRepository.save(hospitalDepartment);

        return new DepartmentCreateResponseDTO(department.getDepartmentName(), department.getDescription(), department.getServicesOffered());
    }

    public DepartmentCreateResponseDTO updateDepartment(int id, DepartmentDTO dto) throws IllegalArgumentException {
        HospitalDepartment existingDepartment = hospitalDepartmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + id));

        if (!existingDepartment.getDepartmentName().equals(dto.getDepartmentName()) &&
                hospitalDepartmentRepository.existsByDepartmentName(dto.getDepartmentName())) {
            throw new ResourceAlreadyExistsException("Department already present: " + dto.getDepartmentName());
        }

        if (!"admin".equalsIgnoreCase(dto.getUserType())) {
            throw new AccessDeniedException("Access Denied for user: " + dto.getUserType() + ", only admins can add departments.");
        }

        existingDepartment.setDepartmentName(dto.getDepartmentName());
        existingDepartment.setDescription(dto.getDescription());
        existingDepartment.setServicesOffered(dto.getServicesOffered());

        HospitalDepartment department = hospitalDepartmentRepository.save(existingDepartment);

        return new DepartmentCreateResponseDTO(department.getDepartmentName(), department.getDescription(), department.getServicesOffered());
    }

    public DepartmentResponseDTO getDepartmentById(int id) {
        HospitalDepartment department = hospitalDepartmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Department not found with ID: " + id));
        ;

        int countDoctors = doctorRepository.countByDepartment_DepartmentId(id);
        int countLabTech = labTechnicianRepository.countByDepartment_DepartmentId(id);
        return DepartmentMapper.toDto(department, countDoctors, countLabTech);
    }

    public List<DepartmentResponseDTO> getAllDepartments() {
        List<HospitalDepartment> departments = hospitalDepartmentRepository.findAll();

        if (departments.isEmpty()) {
            throw new ResourceNotFoundException("No departments found in the system.");
        }

        return departments.stream().map(department -> {
            int countDoctors = doctorRepository.countByDepartment_DepartmentId(department.getDepartmentId());
            int countLabTech = labTechnicianRepository.countByDepartment_DepartmentId(department.getDepartmentId());

            return DepartmentMapper.toDto(department, countDoctors, countLabTech);
        }).collect(Collectors.toList());
    }

    public void deleteDepartmentById(int departmentId) {
        HospitalDepartment department = hospitalDepartmentRepository.findById(departmentId)
                .orElseThrow(() -> new NoSuchElementException("Cannot delete. Department not found with ID: " + departmentId));

        hospitalDepartmentRepository.delete(department);
    }
}
