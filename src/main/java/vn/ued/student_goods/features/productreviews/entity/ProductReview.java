package vn.ued.student_goods.features.productreviews.entity;

import jakarta.persistence.*;
import java.time.Instant;
import vn.ued.student_goods.features.products.entity.Product;
import vn.ued.student_goods.features.purchase.entity.OrderItem;
import vn.ued.student_goods.features.users.entity.AppUser;

@Entity
@Table(name = "product_reviews", uniqueConstraints = @UniqueConstraint(columnNames = {"order_item_id", "reviewer_id"}))
public class ProductReview {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_review_id")
    private Long productReviewId;

    @ManyToOne(optional = false) @JoinColumn(name = "order_item_id")
    private OrderItem orderItem;

    @ManyToOne(optional = false) @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne(optional = false) @JoinColumn(name = "reviewer_id")
    private AppUser reviewer;

    @Column(nullable = false, columnDefinition = "SMALLINT")
    private int rating;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getProductReviewId() { return productReviewId; }
    public void setProductReviewId(Long productReviewId) { this.productReviewId = productReviewId; }
    public OrderItem getOrderItem() { return orderItem; }
    public void setOrderItem(OrderItem orderItem) { this.orderItem = orderItem; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public AppUser getReviewer() { return reviewer; }
    public void setReviewer(AppUser reviewer) { this.reviewer = reviewer; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
