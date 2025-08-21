package system.hospital.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.ActivityLogDTO;
import system.hospital.entities.ActivityLog;
import system.hospital.entities.User;
import system.hospital.mappers.ActivityLogMapper;
import system.hospital.repositories.ActivityLogRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActivityLogService {

    @Autowired
    private ActivityLogRepository activityLogRepository;

    public ActivityLogDTO logUserCreation(User user, String ipAddress) {
        ActivityLogDTO dto = new ActivityLogDTO();
        dto.setUserId(user.getUserId());
        dto.setActionType("UserRegistration");
        dto.setActionTimestamp(LocalDateTime.now());
        dto.setDetails("User '" + user.getUsername() + "' registered successfully.");
        dto.setIpAddress(ipAddress);

        ActivityLog log = ActivityLogMapper.toEntity(dto, user);
        ActivityLog saved = activityLogRepository.save(log);
        return ActivityLogMapper.toDTO(saved);
    }
    public ActivityLogDTO logUserUpdate(User user, String ipAddress) {
        ActivityLogDTO dto = new ActivityLogDTO();
        dto.setUserId(user.getUserId());
        dto.setActionType("UserUpdate");
        dto.setActionTimestamp(LocalDateTime.now());
        dto.setDetails("User '" + user.getUsername() + "' updated profile.");
        dto.setIpAddress(ipAddress);

        ActivityLog log = ActivityLogMapper.toEntity(dto, user);
        ActivityLog saved = activityLogRepository.save(log);
        return ActivityLogMapper.toDTO(saved);
    }

    public ActivityLogDTO logUserAccessById(User user, String ipAddress) {
        ActivityLogDTO dto = new ActivityLogDTO();
        dto.setUserId(user.getUserId());
        dto.setActionType("UserAccess");
        dto.setActionTimestamp(LocalDateTime.now());
        dto.setDetails("User '" + user.getUsername() + "' profile accessed.");
        dto.setIpAddress(ipAddress);

        ActivityLog log = ActivityLogMapper.toEntity(dto, user);
        ActivityLog saved = activityLogRepository.save(log);
        return ActivityLogMapper.toDTO(saved);
    }

    public ActivityLogDTO logUserAccess(User user, String ipAddress) {
        ActivityLogDTO dto = new ActivityLogDTO();
        dto.setUserId(user.getUserId());
        dto.setActionType("UserAccess");
        dto.setActionTimestamp(LocalDateTime.now());
        dto.setDetails("User '" + user.getUsername() + "' profile accessed by username.");
        dto.setIpAddress(ipAddress);

        ActivityLog log = ActivityLogMapper.toEntity(dto, user);
        ActivityLog saved = activityLogRepository.save(log);
        return ActivityLogMapper.toDTO(saved);
    }

    public ActivityLogDTO logApproveRequest(User user, String ipAddress) {
        ActivityLogDTO dto = new ActivityLogDTO();
        dto.setUserId(user.getUserId());
        dto.setActionType("Registration Approval");
        dto.setActionTimestamp(LocalDateTime.now());
        dto.setDetails("User with role '"+user.getUserType()+"' and username '" + user.getUsername() + "' approved by admin.");
        dto.setIpAddress(ipAddress);

        ActivityLog log = ActivityLogMapper.toEntity(dto, user);
        ActivityLog saved = activityLogRepository.save(log);
        return ActivityLogMapper.toDTO(saved);
    }

    public void logBulkUserAccess(int count, String userType, String ipAddress) {
        ActivityLog log = new ActivityLog();
        User user=new User();
        user.setUserType(userType);
        user.setUserId(3);
        user.setUsername("admin");
        if(userType.equalsIgnoreCase("admin")){
            log.setActionType("BulkAdminsAccess");
            log.setActionTimestamp(LocalDateTime.now());
            log.setDetails("Retrieved all Admins. Total count: " + count);
            log.setIpAddress(ipAddress);
            log.setUser(user);
        }else if(userType.equalsIgnoreCase("doctor")){
            log.setActionType("BulkDoctorsAccess");
            log.setActionTimestamp(LocalDateTime.now());
            log.setDetails("Retrieved all Doctors. Total count: " + count);
            log.setIpAddress(ipAddress);
            log.setUser(user);
        }else if(userType.equalsIgnoreCase("patient")){
            log.setActionType("BulkPatientsAccess");
            log.setActionTimestamp(LocalDateTime.now());
            log.setDetails("Retrieved all Patients. Total count: " + count);
            log.setIpAddress(ipAddress);
            log.setUser(user);
        }else if(userType.equalsIgnoreCase("labtech")){
            log.setActionType("BulkLabTechAccess");
            log.setActionTimestamp(LocalDateTime.now());
            log.setDetails("Retrieved all LabTech. Total count: " + count);
            log.setIpAddress(ipAddress);
            log.setUser(user);
        }else {
            log.setActionType("BulkUserAccess");
            log.setActionTimestamp(LocalDateTime.now());
            log.setDetails("Retrieved all users. Total count: " + count);
            log.setIpAddress(ipAddress);
            log.setUser(user);
        }

        activityLogRepository.save(log);
    }

    public void logUserDeletion(User user, String ipAddress) {
        ActivityLog log = new ActivityLog();
//        log.setUserId(user.getUserId());
        log.setActionType("UserDeletion");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("User '" + user.getUsername() + "' deleted.");
        log.setIpAddress(ipAddress);
        log.setUser(user);

        activityLogRepository.save(log);
    }
    public void logLoginAttempt(User user,String username, boolean success, String ipAddress, String reason) {
        ActivityLog log = new ActivityLog();
//        log.setUserId(null); // Optional: resolve userId if needed
        log.setActionType("LoginAttempt");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Login attempt for username '" + username + "': " + reason);
        log.setIpAddress(ipAddress);
        log.setUser(user);
//        log.setStatus(success ? "SUCCESS" : "FAILURE");

        activityLogRepository.save(log);
    }
    public void logDepartmentCreation(User admin, String departmentName, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(admin);
        log.setActionType("DepartmentCreation");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Department '" + departmentName + "' created by admin '" + admin.getUsername() + "'.");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }

    public void logDepartmentUpdate(User admin, int departmentId, String oldName, String newName, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(admin);
        log.setActionType("DepartmentUpdate");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Department ID " + departmentId + " updated from '" + oldName + "' to '" + newName + "' by admin '" + admin.getUsername() + "'.");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }

    public void logDepartmentAccess( int departmentId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        User user=new User();
        user.setUserId(3);
        user.setUsername("admin");
        user.setUserType("admin");
        log.setUser(user);
        log.setActionType("DepartmentAccess");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails( "'Accessed department with ID: " + departmentId);
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }
    public void logAllDepartmentsAccess( int id,String ipAddress) {
        ActivityLog log = new ActivityLog();
        User user=new User();
        user.setUserId(3);
        user.setUsername("admin");
        user.setUserType("admin");
        log.setUser(user);
        log.setActionType("AllDepartmentsAccess");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails( "' accessed all departments list.");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }

    public void logTestTypeCreation(User admin, String testTypeName, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(admin);
        log.setActionType("TestTypeCreation");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Test type '" + testTypeName + "' created by admin '" + admin.getUsername() + "'.");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }
    public void logTestTypeAccess(User user, int testTypeId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("TestTypeAccess");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Test type with ID " + testTypeId + " accessed by '" + user.getUsername() + "'.");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }

    public void logAllTestTypesAccess(User user, int count, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("AllTestTypesAccess");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Accessed all test types. Total count: " + count + " by '" + user.getUsername() + "'.");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }

    public void logTestTypeUpdate(User user, int testTypeId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("TestTypeUpdate");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Test type with ID " + testTypeId + " updated by '" + user.getUsername() + "'.");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }

    public void logTestTypeDeletion(User user, String testTypeName, int testTypeId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("TestTypeDeletion");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Test type '" + testTypeName + "' (ID: " + testTypeId + ") deleted by '" + user.getUsername() + "'.");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }
    public void logPrescriptionCreation(User admin, int prescriptionId, int doctorId, int patientId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(admin);
        log.setActionType("PrescriptionCreation");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Prescription ID " + prescriptionId + " created for patient ID " + patientId + " by doctor ID " + doctorId + ".");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }

    public void logPrescriptionUpdate(User user, int prescriptionId, int doctorId, int patientId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("PrescriptionUpdate");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Prescription ID " + prescriptionId + " updated for patient ID " + patientId + " by doctor ID " + doctorId + ".");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }

    public void logAllPrescriptionsAccess(User user, int count, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("AllPrescriptionsAccess");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Accessed all prescriptions. Total count: " + count + " by '" + user.getUsername() + "'.");
        log.setIpAddress(ipAddress);
        activityLogRepository.save(log);
    }

    public void logPrescriptionAccess(User user, int prescriptionId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("PrescriptionAccess");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Accessed prescription with ID: " + prescriptionId + " by '" + user.getUsername() + "'.");
        log.setIpAddress(ipAddress);
        activityLogRepository.save(log);
    }

    public void logPrescriptionDeletion(User user, int prescriptionId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("PrescriptionDeletion");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Deleted prescription with ID: " + prescriptionId + " by '" + user.getUsername() + "'.");
        log.setIpAddress(ipAddress);
        activityLogRepository.save(log);
    }

    public void logMedicalRecordCreation(User user, int recordEntryId, int doctorId, int patientId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("MedicalRecordCreation");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Medical record entry ID " + recordEntryId + " created for patient ID " + patientId + " by doctor ID " + doctorId + ".");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }
    public void logMedicalRecordUpdate(User user, int recordEntryId, int doctorId, int patientId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("MedicalRecordUpdate");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Medical record entry ID " + recordEntryId + " updated for patient ID " + patientId + " by doctor ID " + doctorId + ".");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }

    public void logMedicalRecordAccess(User user, int recordEntryId, int doctorId, int patientId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("MedicalRecordAccess");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Accessed medical record ID " + recordEntryId + " for patient ID " + patientId + " by doctor ID " + doctorId + ".");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }

    public void logMedicalRecordDeletion(User user, int recordEntryId, int doctorId, int patientId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("MedicalRecordDeletion");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Deleted medical record ID " + recordEntryId + " for patient ID " + patientId + " by doctor ID " + doctorId + ".");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }
    public void logDepartmentDeletion(User user, int departmentId, String departmentName, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("DepartmentDeletion");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Deleted department '" + departmentName + "' with ID " + departmentId + ".");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }

    public void logAppointmentBooking(User user, int appointmentId, int patientId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("AppointmentBooking");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Booked appointment ID " + appointmentId + " for patient ID " + patientId + ".");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }
    public void logAppointmentUpdate(User user, int appointmentId, int doctorId, int patientId, String status, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("AppointmentUpdate");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Updated appointment ID " + appointmentId + " to status '" + status + "' for patient ID " + patientId + " with doctor ID " + doctorId + ".");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }

    public void logAppointmentAccess(User user, int appointmentId, int doctorId, int patientId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("AppointmentAccess");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Accessed appointment ID " + appointmentId + " for patient ID " + patientId + (doctorId != -1 ? " with doctor ID " + doctorId : "") + ".");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }

    public void logAllDiagnosticReportsAccess(User user, int reportCount, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("Accessed all diagnostic reports");
        log.setDetails("Total reports accessed: " + reportCount);
        log.setIpAddress(ipAddress);
        log.setActionTimestamp(LocalDateTime.now());
        activityLogRepository.save(log);
    }
    public void logTestRequestCreation(User user, int requestId, int doctorId, int patientId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("Created Test Request");
        log.setDetails("Test Request ID: " + requestId + ", Doctor ID: " + doctorId + ", Patient ID: " + patientId);
        log.setIpAddress(ipAddress);
        log.setActionTimestamp(LocalDateTime.now());
        activityLogRepository.save(log);
    }


    public void logTestRequestUpdate(User user, int requestId, int doctorId, int patientId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("Updated Test Request");
        log.setDetails("Test Request ID: " + requestId + ", Doctor ID: " + doctorId + ", Patient ID: " + patientId);
        log.setIpAddress(ipAddress);
        log.setActionTimestamp(LocalDateTime.now());
        activityLogRepository.save(log);
    }

    public void logLabTechAssignment(User adminUser, int requestId, int labTechId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(adminUser);
        log.setActionType("Assigned Lab Technician");
        log.setDetails("Lab Technician ID: " + labTechId + " assigned to Test Request ID: " + requestId);
        log.setIpAddress(ipAddress);
        log.setActionTimestamp(LocalDateTime.now());
        activityLogRepository.save(log);
    }
    public void logAllTestRequestsAccess(User user, int count, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("Accessed all test requests");
        log.setDetails("Total test requests accessed: " + count);
        log.setIpAddress(ipAddress);
        log.setActionTimestamp(LocalDateTime.now());
        activityLogRepository.save(log);
    }
    public void logTestRequestAccess(User user, int requestId, int doctorId, int patientId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("Accessed Test Request");
        log.setDetails("Test Request ID: " + requestId + ", Doctor ID: " + doctorId + ", Patient ID: " + patientId);
        log.setIpAddress(ipAddress);
        log.setActionTimestamp(LocalDateTime.now());
        activityLogRepository.save(log);
    }
    public void logTestRequestDeletion(User user, int requestId, String ipAddress) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType("Deleted Test Request");
        log.setDetails("Test Request ID: " + requestId + " was deleted.");
        log.setIpAddress(ipAddress);
        log.setActionTimestamp(LocalDateTime.now());
        activityLogRepository.save(log);
    }

}