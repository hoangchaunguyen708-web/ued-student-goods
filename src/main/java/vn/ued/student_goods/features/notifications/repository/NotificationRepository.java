package vn.ued.student_goods.features.notifications.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.ued.student_goods.features.notifications.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    long countByUserUserIdAndReadFalse(Long userId);
    List<Notification> findTop50ByUserUserIdOrderByCreatedAtDesc(Long userId);
    java.util.Optional<Notification> findByNotificationIdAndUserUserId(Long id, Long userId);
}
