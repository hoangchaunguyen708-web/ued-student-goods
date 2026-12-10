package vn.ued.student_goods.features.notifications.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.features.notifications.entity.Notification;
import vn.ued.student_goods.features.notifications.repository.NotificationRepository;
import vn.ued.student_goods.features.users.entity.AppUser;

@Service
public class NotificationService {
    private final NotificationRepository repository;
    public NotificationService(NotificationRepository repository){this.repository=repository;}
    @Transactional
    public void create(AppUser user, String title, String content, String targetUrl) {
        Notification n=new Notification(); n.setUser(user); n.setTitle(title); n.setContent(content);
        n.setTargetUrl(targetUrl); repository.save(n);
    }
    @Transactional
    public void markRead(Long id, Long userId) {
        repository.findByNotificationIdAndUserUserId(id,userId).ifPresent(n -> n.setRead(true));
    }
    @Transactional
    public void markAllRead(Long userId) {
        repository.findTop50ByUserUserIdOrderByCreatedAtDesc(userId).forEach(n -> n.setRead(true));
    }
}
