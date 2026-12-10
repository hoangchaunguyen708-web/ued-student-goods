package vn.ued.student_goods.features.notifications.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.ued.student_goods.common.Flash;
import vn.ued.student_goods.features.notifications.repository.NotificationRepository;
import vn.ued.student_goods.features.notifications.service.NotificationService;
import vn.ued.student_goods.features.users.entity.AppUser;

@Controller
public class NotificationController {
    private final NotificationRepository notifications;
    private final NotificationService service;
    public NotificationController(NotificationRepository notifications, NotificationService service) {
        this.notifications=notifications; this.service=service;
    }
    @GetMapping("/notifications")
    public String list(@RequestAttribute("me") AppUser me, Model model) {
        model.addAttribute("notifications", notifications.findTop50ByUserUserIdOrderByCreatedAtDesc(me.getUserId()));
        return "notifications/list";
    }
    @PostMapping("/notifications/{id}/read")
    public String read(@RequestAttribute("me") AppUser me, @PathVariable Long id) {
        service.markRead(id,me.getUserId());
        return "redirect:/notifications";
    }
    @PostMapping("/notifications/read-all")
    public String readAll(@RequestAttribute("me") AppUser me, HttpSession session) {
        service.markAllRead(me.getUserId()); Flash.ok(session,"Đã đánh dấu tất cả thông báo là đã đọc.");
        return "redirect:/notifications";
    }
}
