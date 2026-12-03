package vn.ued.student_goods.features.auth.dto;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class SessionInfoDto {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private Long userId;
    private String fullName;
    private String email;
    private String roleCode;
    private String roleName;
    private String sessionId;
    private Long loginAtMillis;
    private Long lastActiveAtMillis;
    private int maxInactiveIntervalSeconds;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Long getLoginAtMillis() {
        return loginAtMillis;
    }

    public void setLoginAtMillis(Long loginAtMillis) {
        this.loginAtMillis = loginAtMillis;
    }

    public Long getLastActiveAtMillis() {
        return lastActiveAtMillis;
    }

    public void setLastActiveAtMillis(Long lastActiveAtMillis) {
        this.lastActiveAtMillis = lastActiveAtMillis;
    }

    public int getMaxInactiveIntervalSeconds() {
        return maxInactiveIntervalSeconds;
    }

    public void setMaxInactiveIntervalSeconds(int maxInactiveIntervalSeconds) {
        this.maxInactiveIntervalSeconds = maxInactiveIntervalSeconds;
    }

    public String getFormattedLoginAt() {
        return formatMillis(loginAtMillis);
    }

    public String getFormattedLastActiveAt() {
        return formatMillis(lastActiveAtMillis);
    }

    private String formatMillis(Long millis) {
        if (millis == null || millis <= 0) {
            return "Không xác định";
        }
        LocalDateTime dt = LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault());
        return dt.format(FORMATTER);
    }
}