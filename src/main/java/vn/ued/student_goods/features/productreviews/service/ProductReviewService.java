package vn.ued.student_goods.features.productreviews.service;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.features.productreviews.entity.ProductReview;
import vn.ued.student_goods.features.productreviews.repository.ProductReviewRepository;
import vn.ued.student_goods.features.purchase.entity.OrderItem;
import vn.ued.student_goods.features.purchase.entity.PurchaseOrder;
import vn.ued.student_goods.features.purchase.service.OrderSupport;
import vn.ued.student_goods.features.users.entity.AppUser;

@Service
@Transactional
public class ProductReviewService {
    private final ProductReviewRepository reviews;
    private final OrderSupport orders;

    public ProductReviewService(ProductReviewRepository reviews, OrderSupport orders) {
        this.reviews = reviews;
        this.orders = orders;
    }

    public ProductReview submit(String orderCode, String orderType, Long productId, AppUser reviewer, int rating, String comment) {
        if (!reviewer.isStudent() || !reviewer.isActive()) throw new BusinessException("Chỉ sinh viên đang hoạt động mới được đánh giá sản phẩm.");
        if (rating < 1 || rating > 5) throw new BusinessException("Vui lòng chọn số sao từ 1 đến 5.");
        String text = comment == null ? "" : comment.trim();
        if (text.length() > 1000) throw new BusinessException("Nhận xét tối đa 1000 ký tự.");

        if (!"BUY".equals(orderType) && !"RENT".equals(orderType)) throw new BusinessException("Loại đơn không hợp lệ.");
        PurchaseOrder order = orders.find(orderCode, orderType);
        if (!order.getBuyer().getUserId().equals(reviewer.getUserId()))
            throw new BusinessException("Chỉ người mua hoặc người thuê của đơn mới được đánh giá sản phẩm.");
        if (!"COMPLETED".equals(order.getOrderStatus())) throw new BusinessException("Chỉ đánh giá sản phẩm sau khi đơn đã hoàn tất.");
        OrderItem item = order.getItem();
        if (item == null || !item.getProduct().getProductId().equals(productId))
            throw new BusinessException("Sản phẩm không khớp với đơn hàng.");
        if (reviews.existsByOrderItem_OrderItemIdAndReviewer_UserId(item.getOrderItemId(), reviewer.getUserId()))
            throw new BusinessException("Bạn đã đánh giá sản phẩm trong đơn này rồi.");

        ProductReview review = new ProductReview();
        review.setOrderItem(item);
        review.setProduct(item.getProduct());
        review.setReviewer(reviewer);
        review.setRating(rating);
        review.setComment(text.isEmpty() ? null : text);
        return reviews.save(review);
    }

    @Transactional(readOnly = true)
    public List<ProductReview> forProduct(Long productId) {
        return reviews.findByProduct_ProductIdOrderByCreatedAtDesc(productId);
    }

    @Transactional(readOnly = true)
    public RatingSummary summary(Long productId) {
        List<Object[]> rows = reviews.stats(productId);
        if (rows.isEmpty()) return new RatingSummary(0, 0);
        Object[] row = rows.get(0);
        return new RatingSummary(((Number) row[0]).doubleValue(), ((Number) row[1]).longValue());
    }

    @Transactional(readOnly = true)
    public boolean hasReviewed(PurchaseOrder order, AppUser reviewer) {
        OrderItem item = order.getItem();
        return item != null && reviews.existsByOrderItem_OrderItemIdAndReviewer_UserId(item.getOrderItemId(), reviewer.getUserId());
    }

    public static class RatingSummary {
        private final double average;
        private final long count;
        public RatingSummary(double average, long count) { this.average = average; this.count = count; }
        public double getAverage() { return average; }
        public long getCount() { return count; }
        public int getRoundedAverage() { return (int) Math.round(average); }
        public String getAverageText() { return String.format(Locale.ROOT, "%.1f", average); }
    }
}
