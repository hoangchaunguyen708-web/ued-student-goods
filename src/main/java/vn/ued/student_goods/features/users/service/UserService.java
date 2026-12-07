package vn.ued.student_goods.features.users.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.features.users.dto.ChangePasswordDto;
import vn.ued.student_goods.features.users.dto.ProfileUpdateDto;
import vn.ued.student_goods.features.users.entity.Role;
import vn.ued.student_goods.features.users.entity.User;
import vn.ued.student_goods.features.users.repository.RoleRepository;
import vn.ued.student_goods.features.users.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    private String hashPassword(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Không hỗ trợ thuật toán SHA-256", e);
        }
    }

    public String encodePassword(String rawPassword) {
        return hashPassword(rawPassword);
    }

    public boolean matchesPassword(String rawPassword, String passwordHash) {
        if (rawPassword == null || passwordHash == null) {
            return false;
        }
        return hashPassword(rawPassword).equalsIgnoreCase(passwordHash) || rawPassword.equals(passwordHash);
    }

    public User getById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản người dùng."));
    }

    @Transactional
    public User updateProfile(Long userId, ProfileUpdateDto dto) {
        User user = getById(userId);

        String fullName = dto.getFullName() != null ? dto.getFullName().trim() : "";
        if (fullName.isEmpty()) {
            throw new IllegalArgumentException("Họ và tên không được để trống.");
        }

        String studentCode = dto.getStudentCode() != null ? dto.getStudentCode().trim() : null;
        if (studentCode != null && studentCode.isEmpty()) {
            studentCode = null;
        }
        if (studentCode != null) {
            userRepository.findByStudentCodeIgnoreCase(studentCode)
                    .filter(existing -> !existing.getUserId().equals(userId))
                    .ifPresent(existing -> {
                        throw new IllegalArgumentException("Mã sinh viên đã được sử dụng bởi tài khoản khác.");
                    });
        }

        String phone = dto.getPhone() != null ? dto.getPhone().trim() : null;
        if (phone != null && !phone.isEmpty() && !phone.matches("^[0-9+\\-\\s]{8,20}$")) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ.");
        }

        String avatarUrl = dto.getAvatarUrl() != null ? dto.getAvatarUrl().trim() : null;
        if (avatarUrl != null && !avatarUrl.isEmpty()
                && !avatarUrl.startsWith("http://")
                && !avatarUrl.startsWith("https://")
                && !avatarUrl.startsWith("/")) {
            throw new IllegalArgumentException("Đường dẫn ảnh đại diện phải bắt đầu bằng http://, https:// hoặc /.");
        }

        user.setFullName(fullName);
        user.setStudentCode(studentCode);
        user.setFaculty(dto.getFaculty() != null && !dto.getFaculty().trim().isEmpty() ? dto.getFaculty().trim() : null);
        user.setPhone(phone != null && !phone.isEmpty() ? phone : null);
        user.setAvatarUrl(avatarUrl != null && !avatarUrl.isEmpty() ? avatarUrl : null);

        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordDto dto) {
        User user = getById(userId);

        if (dto.getCurrentPassword() == null || dto.getCurrentPassword().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu hiện tại.");
        }
        if (!matchesPassword(dto.getCurrentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
        }
        if (dto.getNewPassword() == null || dto.getNewPassword().length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        if (dto.getNewPassword().equals(dto.getCurrentPassword())) {
            throw new IllegalArgumentException("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Xác nhận mật khẩu mới không khớp.");
        }

        user.setPasswordHash(hashPassword(dto.getNewPassword()));
        userRepository.save(user);
    }

    public List<User> searchUsers(String keyword, String roleCode) {
        String normalizedKeyword = keyword != null ? keyword.trim() : "";
        String normalizedRole = roleCode != null ? roleCode.trim().toUpperCase(Locale.ROOT) : "";
        if ("ALL".equals(normalizedRole)) {
            normalizedRole = "";
        }
        return userRepository.searchUsers(normalizedKeyword, normalizedRole);
    }

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Transactional
    public void updateUserRole(Long actorUserId, Long targetUserId, String roleCode) {
        if (actorUserId.equals(targetUserId)) {
            throw new IllegalArgumentException("Không thể tự thay đổi vai trò của chính tài khoản đang đăng nhập.");
        }
        if (roleCode == null || roleCode.isBlank()) {
            throw new IllegalArgumentException("Vai trò không hợp lệ.");
        }
        Role role = roleRepository.findByRoleCode(roleCode.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vai trò: " + roleCode));

        User targetUser = getById(targetUserId);
        targetUser.setRole(role);
        userRepository.save(targetUser);
    }

    @Transactional
    public void updateUserStatus(Long actorUserId, Long targetUserId, String status) {
        if (actorUserId.equals(targetUserId)) {
            throw new IllegalArgumentException("Không thể tự khóa hoặc đổi trạng thái của chính tài khoản đang đăng nhập.");
        }
        String normalizedStatus = status != null ? status.trim().toUpperCase(Locale.ROOT) : "";
        if (!"ACTIVE".equals(normalizedStatus) && !"LOCKED".equals(normalizedStatus)) {
            throw new IllegalArgumentException("Trạng thái tài khoản chỉ hỗ trợ ACTIVE hoặc LOCKED.");
        }

        User targetUser = getById(targetUserId);
        targetUser.setAccountStatus(normalizedStatus);
        userRepository.save(targetUser);
    }
}