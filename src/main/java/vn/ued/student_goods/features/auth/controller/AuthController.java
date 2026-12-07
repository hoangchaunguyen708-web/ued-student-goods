package vn.ued.student_goods.features.auth.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.ued.student_goods.features.auth.dto.LoginRequestDto;
import vn.ued.student_goods.features.auth.dto.RegisterRequestDto;
import vn.ued.student_goods.features.auth.dto.SessionInfoDto;
import vn.ued.student_goods.features.auth.service.AuthService;
import vn.ued.student_goods.features.users.controller.UserController;
import vn.ued.student_goods.features.users.entity.User;
import vn.ued.student_goods.features.users.service.UserService;

@Controller
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    private Long currentUserId(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object rawId = session.getAttribute(UserController.SESSION_USER_ID);
        if (rawId instanceof Long id) {
            return id;
        }
        if (rawId instanceof Integer id) {
            return id.longValue();
        }
        return null;
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterRequestDto());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String handleRegister(@ModelAttribute("registerForm") RegisterRequestDto form,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        try {
            authService.register(form);
            redirectAttributes.addFlashAttribute("successMessage", "Đăng ký tài khoản thành công. Vui lòng đăng nhập.");
            return "redirect:/login";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("registerForm", form);
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new LoginRequestDto());
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String handleLogin(@ModelAttribute("loginForm") LoginRequestDto form,
                              HttpSession session,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        try {
            User user = authService.login(form);
            long now = System.currentTimeMillis();

            session.setAttribute(UserController.SESSION_USER_ID, user.getUserId());
            session.setAttribute(UserController.SESSION_USER_EMAIL, user.getEmail());
            session.setAttribute(UserController.SESSION_USER_NAME, user.getFullName());
            session.setAttribute(UserController.SESSION_USER_ROLE,
                    user.getRole() != null ? user.getRole().getRoleCode() : "STUDENT");
            session.setAttribute(UserController.SESSION_LOGIN_AT, now);
            session.setAttribute(UserController.SESSION_LAST_ACTIVE_AT, now);

            redirectAttributes.addFlashAttribute("successMessage", "Chào mừng " + user.getFullName() + " đã đăng nhập.");
            return "redirect:/session";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("loginForm", form);
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/login";
        }
    }

    @GetMapping("/session")
    public String sessionPage(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Long userId = currentUserId(session);
        if (userId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Bạn chưa đăng nhập hoặc phiên làm việc đã hết hạn.");
            return "redirect:/login";
        }

        User user = userService.getById(userId);
        long now = System.currentTimeMillis();
        session.setAttribute(UserController.SESSION_LAST_ACTIVE_AT, now);

        SessionInfoDto info = new SessionInfoDto();
        info.setUserId(user.getUserId());
        info.setFullName(user.getFullName());
        info.setEmail(user.getEmail());
        info.setRoleCode(user.getRole() != null ? user.getRole().getRoleCode() : "STUDENT");
        info.setRoleName(user.getRole() != null ? user.getRole().getRoleName() : "Sinh viên");
        info.setSessionId(session.getId());

        Object loginAt = session.getAttribute(UserController.SESSION_LOGIN_AT);
        info.setLoginAtMillis(loginAt instanceof Long l ? l : now);
        info.setLastActiveAtMillis(now);
        info.setMaxInactiveIntervalSeconds(session.getMaxInactiveInterval());

        model.addAttribute("sessionInfo", info);
        model.addAttribute("user", user);
        return "auth/session";
    }

    @PostMapping("/logout")
    public String handleLogout(HttpSession session, RedirectAttributes redirectAttributes) {
        if (session != null) {
            session.invalidate();
        }
        redirectAttributes.addFlashAttribute("successMessage", "Bạn đã đăng xuất khỏi hệ thống.");
        return "redirect:/login";
    }
}