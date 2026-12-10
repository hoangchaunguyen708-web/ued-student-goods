package vn.ued.student_goods.features.notifications.entity;

import jakarta.persistence.*;
import java.time.Instant;
import vn.ued.student_goods.features.users.entity.AppUser;

@Entity
@Table(name = "notifications")
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Long notificationId;
    @ManyToOne(optional = false) @JoinColumn(name = "user_id")
    private AppUser user;
    @Column(nullable=false, length=180) private String title;
    @Column(columnDefinition="TEXT") private String content;
    @Column(name="target_url", length=500) private String targetUrl;
    @Column(name="is_read", nullable=false) private boolean read=false;
    @Column(name="created_at", nullable=false) private Instant createdAt=Instant.now();
    public Long getNotificationId(){return notificationId;}
    public AppUser getUser(){return user;}
    public void setUser(AppUser user){this.user=user;}
    public String getTitle(){return title;}
    public void setTitle(String title){this.title=title;}
    public String getContent(){return content;}
    public void setContent(String content){this.content=content;}
    public String getTargetUrl(){return targetUrl;}
    public void setTargetUrl(String targetUrl){this.targetUrl=targetUrl;}
    public boolean isRead(){return read;}
    public void setRead(boolean read){this.read=read;}
    public Instant getCreatedAt(){return createdAt;}
}
