package system.hospital.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import system.hospital.dto.ActivityLogDTO;
import system.hospital.entities.ActivityLog;
import system.hospital.entities.User;
import system.hospital.mappers.ActivityLogMapper;
import system.hospital.repositories.ActivityLogRepository;

import java.time.LocalDateTime;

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

    public void logBulkUserAccess(int count, String ipAddress) {
        ActivityLog log = new ActivityLog();
         // Optional: could be system/admin ID if available
        log.setActionType("BulkUserAccess");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Retrieved all users. Total count: " + count);
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }
    public void logUserDeletion(User user, String ipAddress) {
        ActivityLog log = new ActivityLog();
//        log.setUserId(user.getUserId());
        log.setActionType("UserDeletion");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("User '" + user.getUsername() + "' deleted.");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }
    public void logLoginAttempt(String username, boolean success, String ipAddress, String reason) {
        ActivityLog log = new ActivityLog();
//        log.setUserId(null); // Optional: resolve userId if needed
        log.setActionType("LoginAttempt");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails("Login attempt for username '" + username + "': " + reason);
        log.setIpAddress(ipAddress);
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
//        log.setUser(user);
        log.setActionType("DepartmentAccess");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails( "' accessed department with ID: " + departmentId);
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }
    public void logAllDepartmentsAccess( int id,String ipAddress) {
        ActivityLog log = new ActivityLog();
//        log.setUser();
        log.setActionType("AllDepartmentsAccess");
        log.setActionTimestamp(LocalDateTime.now());
        log.setDetails( "' accessed all departments list.");
        log.setIpAddress(ipAddress);

        activityLogRepository.save(log);
    }
}