package system.hospital.services;
//done
import jakarta.servlet.http.HttpServletRequest;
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
import system.hospital.repositories.UserRepository;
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
    private HttpServletRequest request;

    @Autowired
    private LabTechnicianRepository labTechnicianRepository;

    @Autowired NotificationService notificationService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ActivityLogService activityLogService;

    public DepartmentCreateResponseDTO addDepartment(DepartmentDTO dto) throws IllegalArgumentException {

        if (hospitalDepartmentRepository.existsByDepartmentName(dto.getDepartmentName())) {
            throw new ResourceAlreadyExistsException("Department with Name: " + dto.getDepartmentName() + " already exists.");
        }

        if (!"admin".equalsIgnoreCase(dto.getUserType())) {
            throw new AccessDeniedException("Access Denied for user: " + dto.getUserType() + ", only admins can add departments.");
        }

        HospitalDepartment hospitalDepartment = DepartmentMapper.toEntity(dto);
        HospitalDepartment department = hospitalDepartmentRepository.save(hospitalDepartment);
        User adminUser = userRepository.findById(dto.getAdminId())
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found with ID: " + dto.getAdminId()));

        notificationService.createDepartmentAddedNotification(dto.getAdminId(), department.getDepartmentName());
        activityLogService.logDepartmentCreation(adminUser, department.getDepartmentName(),request.getRemoteAddr() );

        return new DepartmentCreateResponseDTO(department.getDepartmentName(), department.getDescription(), department.getServicesOffered());
    }

    public DepartmentCreateResponseDTO updateDepartment(int departmentId, DepartmentDTO dto) throws IllegalArgumentException {
        HospitalDepartment existingDepartment = hospitalDepartmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + departmentId));

        if (!existingDepartment.getDepartmentName().equals(dto.getDepartmentName()) &&
                hospitalDepartmentRepository.existsByDepartmentName(dto.getDepartmentName())) {
            throw new ResourceAlreadyExistsException("Department already present: " + dto.getDepartmentName());
        }

        if (!"admin".equalsIgnoreCase(dto.getUserType())) {
            throw new AccessDeniedException("Access Denied for user: " + dto.getUserType() + ", only admins can add departments.");
        }
        String oldName = existingDepartment.getDepartmentName();
//        String oldDescription = existingDepartment.getDescription();
//        String oldServices = existingDepartment.getServicesOffered();

        existingDepartment.setDepartmentName(dto.getDepartmentName());
        existingDepartment.setDescription(dto.getDescription());
        existingDepartment.setServicesOffered(dto.getServicesOffered());

        HospitalDepartment department = hospitalDepartmentRepository.save(existingDepartment);
      //  notificationService.createDepartmentAddedNotification(dto.getAddedByUserId(), department.getDepartmentName());
        User adminUser = userRepository.findById(dto.getAdminId())
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found with ID: " + dto.getAdminId()));

        String ipAddress = request.getRemoteAddr(); // Inject HttpServletRequest
        activityLogService.logDepartmentUpdate(adminUser, departmentId, oldName, dto.getDepartmentName(), ipAddress);

        return new DepartmentCreateResponseDTO(department.getDepartmentName(), department.getDescription(), department.getServicesOffered());
    }

    public DepartmentResponseDTO getDepartmentById(int departmentId) {
        HospitalDepartment department = hospitalDepartmentRepository.findById(departmentId)
                .orElseThrow(() -> new NoSuchElementException("Department not found with ID: " + departmentId));
        ;

        int countDoctors = doctorRepository.countByDepartment_DepartmentId(departmentId);
        int countLabTech = labTechnicianRepository.countByDepartment_DepartmentId(departmentId);
      //  User currentUser = getCurrentUser(); // Implement this based on your auth system
        String ipAddress = request.getRemoteAddr(); // Inject HttpServletRequest
        activityLogService.logDepartmentAccess( departmentId, ipAddress);


        return DepartmentMapper.toDto(department, countDoctors, countLabTech);
    }

    public List<DepartmentResponseDTO> getAllDepartments() {
        List<HospitalDepartment> departments = hospitalDepartmentRepository.findAll();

        if (departments.isEmpty()) {
            throw new ResourceNotFoundException("No departments found in the system.");
        }

        //User currentUser = getCurrentUser(); // Implement based on your auth system

        return departments.stream().map(department -> {
            int countDoctors = doctorRepository.countByDepartment_DepartmentId(department.getDepartmentId());
            int countLabTech = labTechnicianRepository.countByDepartment_DepartmentId(department.getDepartmentId());
            String ipAddress = request.getRemoteAddr(); // Inject HttpServletRequest
            activityLogService.logAllDepartmentsAccess( department.getDepartmentId(),ipAddress);

            return DepartmentMapper.toDto(department, countDoctors, countLabTech);
        }).collect(Collectors.toList());
    }

    public void deleteDepartmentById(int departmentId) {
        HospitalDepartment department = hospitalDepartmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + departmentId));

        hospitalDepartmentRepository.delete(department);

        // Activity logging
        User admin = new User();
        admin.setUserId(1); // Example admin ID
        admin.setUsername("admin");
        admin.setUserType("ADMIN");

        String ipAddress = "192.168.1.100";

        activityLogService.logDepartmentDeletion(admin, departmentId, department.getDepartmentName(), ipAddress);
    }
}
