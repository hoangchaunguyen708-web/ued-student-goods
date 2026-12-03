package vn.ued.student_goods.features.users.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.ued.student_goods.features.users.dto.ChangePasswordDto;
import vn.ued.student_goods.features.users.dto.ProfileUpdateDto;
import vn.ued.student_goods.features.users.entity.User;
import vn.ued.student_goods.features.users.service.UserService;

@Controller
public class UserController {

    public static final String SESSION_USER_ID = "AUTH_USER_ID";
    public static final String SESSION_USER_EMAIL = "AUTH_USER_EMAIL";
    public static final String SESSION_USER_NAME = "AUTH_USER_NAME";
    public static final String SESSION_USER_ROLE = "AUTH_USER_ROLE";
    public static final String SESSION_LOGIN_AT = "AUTH_LOGIN_AT";
    public static final String SESSION_LAST_ACTIVE_AT = "AUTH_LAST_ACTIVE_AT";

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    private Long currentUserId(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object rawId = session.getAttribute(SESSION_USER_ID);
        if (rawId instanceof Long id) {
            return id;
        }
        if (rawId instanceof Integer id) {
            return id.longValue();
        }
        return null;
    }

    private boolean isAdmin(User user) {
        return user != null && user.getRole() != null && "ADMIN".equalsIgnoreCase(user.getRole().getRoleCode());
    }

    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Long userId = currentUserId(session);
        if (userId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng đăng nhập để xem hồ sơ cá nhân.");
            return "redirect:/login";
        }

        User user = userService.getById(userId);
        ProfileUpdateDto form = new ProfileUpdateDto();
        form.setFullName(user.getFullName());
        form.setStudentCode(user.getStudentCode());
        form.setFaculty(user.getFaculty());
        form.setPhone(user.getPhone());
        form.setAvatarUrl(user.getAvatarUrl());

        model.addAttribute("user", user);
        model.addAttribute("profileForm", form);
        return "users/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute("profileForm") ProfileUpdateDto form,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Long userId = currentUserId(session);
        if (userId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Phiên đăng nhập đã hết hạn.");
            return "redirect:/login";
        }

        try {
            User updated = userService.updateProfile(userId, form);
            session.setAttribute(SESSION_USER_NAME, updated.getFullName());
            session.setAttribute(SESSION_LAST_ACTIVE_AT, System.currentTimeMillis());
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật hồ sơ cá nhân thành công.");
            return "redirect:/profile";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("user", userService.getById(userId));
            model.addAttribute("profileForm", form);
            model.addAttribute("errorMessage", ex.getMessage());
            return "users/profile";
        }
    }

    @GetMapping("/change-password")
    public String changePasswordPage(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Long userId = currentUserId(session);
        if (userId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng đăng nhập để đổi mật khẩu.");
            return "redirect:/login";
        }

        model.addAttribute("user", userService.getById(userId));
        model.addAttribute("passwordForm", new ChangePasswordDto());
        return "users/change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@ModelAttribute("passwordForm") ChangePasswordDto form,
                                 HttpSession session,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        Long userId = currentUserId(session);
        if (userId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Phiên đăng nhập đã hết hạn.");
            return "redirect:/login";
        }

        try {
            userService.changePassword(userId, form);
            session.setAttribute(SESSION_LAST_ACTIVE_AT, System.currentTimeMillis());
            redirectAttributes.addFlashAttribute("successMessage", "Đổi mật khẩu thành công.");
            return "redirect:/change-password";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("user", userService.getById(userId));
            model.addAttribute("passwordForm", form);
            model.addAttribute("errorMessage", ex.getMessage());
            return "users/change-password";
        }
    }

    @GetMapping("/admin/users")
    public String adminUsersPage(@RequestParam(name = "keyword", required = false) String keyword,
                                 @RequestParam(name = "role", required = false) String role,
                                 HttpSession session,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        Long userId = currentUserId(session);
        if (userId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng đăng nhập để truy cập trang quản trị.");
            return "redirect:/login";
        }

        User currentUser = userService.getById(userId);
        if (!isAdmin(currentUser)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Bạn không có quyền truy cập chức năng quản lý tài khoản (chỉ dành cho ADMIN).");
            return "redirect:/";
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("users", userService.searchUsers(keyword, role));
        model.addAttribute("roles", userService.getAllRoles());
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedRole", role != null ? role : "");
        return "users/admin-users";
    }

    @PostMapping("/admin/users/role")
    public String updateUserRole(@RequestParam("userId") Long targetUserId,
                                 @RequestParam("roleCode") String roleCode,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Long userId = currentUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getById(userId);
        if (!isAdmin(currentUser)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Bạn không có quyền thay đổi vai trò tài khoản.");
            return "redirect:/";
        }

        try {
            userService.updateUserRole(userId, targetUserId, roleCode);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật vai trò tài khoản thành công.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/status")
    public String updateUserStatus(@RequestParam("userId") Long targetUserId,
                                   @RequestParam("status") String status,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        Long userId = currentUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getById(userId);
        if (!isAdmin(currentUser)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Bạn không có quyền thay đổi trạng thái tài khoản.");
            return "redirect:/";
        }

        try {
            userService.updateUserStatus(userId, targetUserId, status);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật trạng thái tài khoản thành công.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }
}