package vn.ued.student_goods.features.productreviews.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.ued.student_goods.features.productreviews.entity.ProductReview;

public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {
    boolean existsByOrderItem_OrderItemIdAndReviewer_UserId(Long orderItemId, Long reviewerId);

    List<ProductReview> findByProduct_ProductIdOrderByCreatedAtDesc(Long productId);

    @Query("select coalesce(avg(r.rating), 0), count(r) from ProductReview r where r.product.productId = :productId")
    List<Object[]> stats(@Param("productId") Long productId);
}
