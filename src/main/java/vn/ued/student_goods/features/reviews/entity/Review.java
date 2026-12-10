package vn.ued.student_goods.features.reviews.entity;

import jakarta.persistence.*;
import java.time.Instant;
import vn.ued.student_goods.features.purchase.entity.OrderItem;
import vn.ued.student_goods.features.users.entity.AppUser;

/** Đánh giá giữa hai bên sau khi giao dịch hoàn tất (bảng reviews). */
@Entity
@Table(name = "reviews", uniqueConstraints = @UniqueConstraint(columnNames = {"order_item_id", "reviewer_id"}))
public class Review {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "review_id")
    private Long reviewId;
    @ManyToOne(optional = false) @JoinColumn(name = "order_item_id")
    private OrderItem orderItem;
    @ManyToOne(optional = false) @JoinColumn(name = "reviewer_id")
    private AppUser reviewer;
    @ManyToOne(optional = false) @JoinColumn(name = "reviewee_id")
    private AppUser reviewee;
    @Column(nullable = false, columnDefinition = "SMALLINT")
    private int rating;
    @Column(columnDefinition = "TEXT")
    private String comment;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getReviewId() { return reviewId; }
    public void setReviewId(Long reviewId) { this.reviewId = reviewId; }

    public OrderItem getOrderItem() { return orderItem; }
    public void setOrderItem(OrderItem orderItem) { this.orderItem = orderItem; }

    public AppUser getReviewer() { return reviewer; }
    public void setReviewer(AppUser reviewer) { this.reviewer = reviewer; }

    public AppUser getReviewee() { return reviewee; }
    public void setReviewee(AppUser reviewee) { this.reviewee = reviewee; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
