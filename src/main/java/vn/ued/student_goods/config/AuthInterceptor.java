package vn.ued.student_goods.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import vn.ued.student_goods.common.Flash;
import vn.ued.student_goods.common.WebUtil;
import vn.ued.student_goods.features.users.entity.AppUser;
import vn.ued.student_goods.features.users.repository.UserRepository;
import vn.ued.student_goods.features.users.service.UserService;
import vn.ued.student_goods.features.favorites.repository.FavoriteRepository;
import vn.ued.student_goods.features.notifications.repository.NotificationRepository;

/**
 * Quản lý phiên đăng nhập (M04): nạp người dùng hiện tại, kiểm tra CSRF,
 * phân quyền theo URL và nạp dữ liệu dùng chung cho giao diện.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {
    public static final String SESSION_UID = "uid";
    public static final String SESSION_CSRF = "csrf";

    private final UserRepository users;
    private final UserService userService;
    private final boolean demo;
    private final FavoriteRepository favorites;
    private final NotificationRepository notifications;

    public AuthInterceptor(UserRepository users, UserService userService,
                           @Value("${app.demo-login:true}") boolean demo,
                           FavoriteRepository favorites, NotificationRepository notifications) {
        this.users = users;
        this.userService = userService;
        this.demo = demo;
        this.favorites = favorites;
        this.notifications = notifications;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        HttpSession session = req.getSession(true);
        if (session.getAttribute(SESSION_CSRF) == null) {
            session.setAttribute(SESSION_CSRF, UUID.randomUUID().toString());
        }

        AppUser me = null;
        Object uid = session.getAttribute(SESSION_UID);
        if (uid instanceof Long id) {
            me = users.findById(id).orElse(null);
            if (me != null && !me.isActive()) {
                session.removeAttribute(SESSION_UID);
                Flash.error(session, "Tài khoản của bạn đang bị khóa. Vui lòng liên hệ quản trị viên.");
                me = null;
            } else if (me == null) {
                session.removeAttribute(SESSION_UID);
            }
        }

        String path = req.getRequestURI();

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String token = req.getParameter("_csrf");
            if (token == null || !token.equals(session.getAttribute(SESSION_CSRF))) {
                Flash.error(session, "Phiên làm việc không hợp lệ, vui lòng thử lại.");
                res.sendRedirect(WebUtil.back(req, "/"));
                return false;
            }
        }

        boolean open = path.equals("/") || path.equals("/login") || path.equals("/login/quick")
                || path.equals("/register") || path.equals("/products") || path.matches("/products/\\d+");
        if (!open && me == null) {
            String next = path;
            if ("GET".equalsIgnoreCase(req.getMethod()) && req.getQueryString() != null) {
                next = path + "?" + req.getQueryString();
            }
            String suffix = "GET".equalsIgnoreCase(req.getMethod())
                    ? "?next=" + URLEncoder.encode(next, StandardCharsets.UTF_8) : "";
            res.sendRedirect("/login" + suffix);
            return false;
        }

        if (me != null) {
            boolean denied = false;
            if (path.startsWith("/admin") && !me.isAdmin()) denied = true;
            else if (path.startsWith("/staff") && !(me.isStaff() || me.isAdmin())) denied = true;
            else if ((path.startsWith("/my/") || path.startsWith("/orders") || path.startsWith("/students")
                    || path.matches("/products/\\d+/(buy|rent|reviews)")) && !me.isStudent()) denied = true;
            if (denied) {
                Flash.error(session, "Chức năng này không thuộc quyền của vai trò " + me.getRoleName() + ".");
                res.sendRedirect("/dashboard");
                return false;
            }
            req.setAttribute("me", me);
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest req, HttpServletResponse res, Object handler, ModelAndView mv) {
        if (mv == null || mv.getViewName() == null || mv.getViewName().startsWith("redirect:")) return;
        HttpSession session = req.getSession(true);
        mv.addObject("me", req.getAttribute("me"));
        mv.addObject("csrf", session.getAttribute(SESSION_CSRF));
        mv.addObject("path", req.getRequestURI());
        mv.addObject("flashOk", session.getAttribute(Flash.OK));
        mv.addObject("flashError", session.getAttribute(Flash.ERROR));
        session.removeAttribute(Flash.OK);
        session.removeAttribute(Flash.ERROR);
        List<AppUser> quick = List.of();
        if (demo && req.getAttribute("me") != null) quick = userService.demoAccounts();
        mv.addObject("quickAccounts", quick);
        AppUser current = (AppUser) req.getAttribute("me");

if (current != null) {
    mv.addObject("favoriteProductIds",
            favorites.findProductIdsByUserId(current.getUserId()));

    // Đếm thông báo chưa đọc
    mv.addObject("unreadNotificationCount",
            notifications.countByUserUserIdAndReadFalse(current.getUserId()));

    // Lấy 8 thông báo mới nhất
    mv.addObject("recentNotifications",
            notifications.findTop50ByUserUserIdOrderByCreatedAtDesc(
                    current.getUserId()));
} else {
    mv.addObject("favoriteProductIds", List.of());
    mv.addObject("unreadNotificationCount", 0L);
    mv.addObject("recentNotifications", List.of());
}

    }
}
