package system.hospital.mappers;

import system.hospital.dto.ActivityLogDTO;
import system.hospital.entities.ActivityLog;
import system.hospital.entities.User;

public class ActivityLogMapper {

    public static ActivityLog toEntity(ActivityLogDTO dto, User user) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setActionType(dto.getActionType());
        log.setActionTimestamp(dto.getActionTimestamp());
        log.setDetails(dto.getDetails());
        log.setIpAddress(dto.getIpAddress());
        return log;
    }

    public static ActivityLogDTO toDTO(ActivityLog log) {
        ActivityLogDTO dto = new ActivityLogDTO();
        dto.setLogId(log.getLogId());
        dto.setUserId(log.getUser().getUserId());
        dto.setActionType(log.getActionType());
        dto.setActionTimestamp(log.getActionTimestamp());
        dto.setDetails(log.getDetails());
        dto.setIpAddress(log.getIpAddress());
        return dto;
    }
}