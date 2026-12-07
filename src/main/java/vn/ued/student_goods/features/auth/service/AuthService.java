package vn.ued.student_goods.features.auth.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.features.auth.dto.LoginRequestDto;
import vn.ued.student_goods.features.auth.dto.RegisterRequestDto;
import vn.ued.student_goods.features.users.entity.Role;
import vn.ued.student_goods.features.users.entity.User;
import vn.ued.student_goods.features.users.repository.RoleRepository;
import vn.ued.student_goods.features.users.repository.UserRepository;
import vn.ued.student_goods.features.users.service.UserService;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserService userService;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       UserService userService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userService = userService;
    }

    @Transactional
    public User register(RegisterRequestDto dto) {
        String fullName = dto.getFullName() != null ? dto.getFullName().trim() : "";
        if (fullName.isEmpty()) {
            throw new IllegalArgumentException("Họ và tên không được để trống.");
        }

        String email = dto.getEmail() != null ? dto.getEmail().trim().toLowerCase(Locale.ROOT) : "";
        if (email.isEmpty() || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Địa chỉ email không hợp lệ.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email này đã được đăng ký tài khoản.");
        }

        String studentCode = dto.getStudentCode() != null ? dto.getStudentCode().trim() : null;
        if (studentCode != null && studentCode.isEmpty()) {
            studentCode = null;
        }
        if (studentCode != null && userRepository.existsByStudentCodeIgnoreCase(studentCode)) {
            throw new IllegalArgumentException("Mã sinh viên này đã được sử dụng.");
        }

        String phone = dto.getPhone() != null ? dto.getPhone().trim() : null;
        if (phone != null && !phone.isEmpty() && !phone.matches("^[0-9+\\-\\s]{8,20}$")) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ.");
        }

        String password = dto.getPassword();
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự.");
        }
        if (!password.equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }

        Role studentRole = roleRepository.findByRoleCode("STUDENT")
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy vai trò STUDENT trong hệ thống."));

        User newUser = new User();
        newUser.setRole(studentRole);
        newUser.setFullName(fullName);
        newUser.setStudentCode(studentCode);
        newUser.setEmail(email);
        newUser.setFaculty(dto.getFaculty() != null && !dto.getFaculty().trim().isEmpty() ? dto.getFaculty().trim() : null);
        newUser.setPhone(phone != null && !phone.isEmpty() ? phone : null);
        newUser.setPasswordHash(userService.encodePassword(password));
        newUser.setAccountStatus("ACTIVE");

        return userRepository.save(newUser);
    }

    public User login(LoginRequestDto dto) {
        String email = dto.getEmail() != null ? dto.getEmail().trim().toLowerCase(Locale.ROOT) : "";
        String password = dto.getPassword() != null ? dto.getPassword() : "";

        if (email.isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ email và mật khẩu.");
        }

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Email hoặc mật khẩu không chính xác."));

        if (!userService.matchesPassword(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Email hoặc mật khẩu không chính xác.");
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getAccountStatus())) {
            throw new IllegalArgumentException("Tài khoản của bạn hiện đang bị khóa hoặc không hoạt động.");
        }

        return user;
    }
}