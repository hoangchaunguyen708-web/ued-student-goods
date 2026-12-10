package vn.ued.student_goods.features.reviews.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.ued.student_goods.features.reviews.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByOrderItem_OrderItemIdAndReviewer_UserId(Long orderItemId, Long reviewerId);

    List<Review> findByOrderItem_OrderItemIdOrderByCreatedAtAsc(Long orderItemId);

    List<Review> findByOrderItem_Product_ProductIdAndReviewee_UserIdOrderByCreatedAtDesc(Long productId, Long revieweeId);

    /** Một dòng: [điểm trung bình, số đánh giá] của những đánh giá dành cho người dùng. */
    @Query("select coalesce(avg(r.rating), 0), count(r) from Review r where r.reviewee.userId = :uid")
    List<Object[]> stats(@Param("uid") Long uid);
}
