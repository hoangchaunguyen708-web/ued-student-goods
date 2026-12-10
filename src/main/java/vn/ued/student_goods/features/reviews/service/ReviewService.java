package vn.ued.student_goods.features.reviews.service;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.features.purchase.entity.OrderItem;
import vn.ued.student_goods.features.purchase.entity.PurchaseOrder;
import vn.ued.student_goods.features.purchase.service.OrderSupport;
import vn.ued.student_goods.features.reviews.entity.Review;
import vn.ued.student_goods.features.reviews.repository.ReviewRepository;
import vn.ued.student_goods.features.users.entity.AppUser;

/** M41: đánh giá giao dịch giữa người mua / người thuê và người bán / chủ đồ sau khi đơn hoàn tất. */
@Service
@Transactional
public class ReviewService {
    public static final int MAX_COMMENT = 1000;

    private final ReviewRepository reviews;
    private final OrderSupport orders;

    public ReviewService(ReviewRepository reviews, OrderSupport orders) {
        this.reviews = reviews;
        this.orders = orders;
    }

    /** Gửi đánh giá cho đối phương trong đơn. type là "BUY" hoặc "RENT". */
    public Review submit(String code, String type, AppUser reviewer, int rating, String comment) {
        PurchaseOrder o = orders.find(code, type);
        boolean isBuyer = o.getBuyer().getUserId().equals(reviewer.getUserId());
        boolean isSeller = o.getSeller().getUserId().equals(reviewer.getUserId());
        if (!isBuyer && !isSeller) throw new BusinessException("Chỉ hai bên của đơn mới được đánh giá giao dịch này.");
        if (!"COMPLETED".equals(o.getOrderStatus())) throw new BusinessException("Chỉ đánh giá được khi đơn đã hoàn tất.");
        if (rating < 1 || rating > 5) throw new BusinessException("Vui lòng chọn số sao từ 1 đến 5.");
        String text = comment == null ? "" : comment.trim();
        if (text.length() > MAX_COMMENT) throw new BusinessException("Nhận xét tối đa " + MAX_COMMENT + " ký tự.");
        OrderItem item = o.getItem();
        if (item == null) throw new BusinessException("Đơn không có sản phẩm để đánh giá.");
        if (reviews.existsByOrderItem_OrderItemIdAndReviewer_UserId(item.getOrderItemId(), reviewer.getUserId()))
            throw new BusinessException("Bạn đã đánh giá giao dịch này rồi.");

        Review r = new Review();
        r.setOrderItem(item);
        r.setReviewer(reviewer);
        r.setReviewee(isBuyer ? o.getSeller() : o.getBuyer());
        r.setRating(rating);
        r.setComment(text.isEmpty() ? null : text);
        return reviews.save(r);
    }

    /** Dữ liệu hiển thị khung đánh giá trong trang chi tiết đơn. */
    @Transactional(readOnly = true)
    public ReviewPanel panel(PurchaseOrder o, AppUser viewer) {
        OrderItem item = o.getItem();
        List<Review> list = item == null ? List.of()
                : reviews.findByOrderItem_OrderItemIdOrderByCreatedAtAsc(item.getOrderItemId());
        boolean isBuyer = o.getBuyer().getUserId().equals(viewer.getUserId());
        boolean isSeller = o.getSeller().getUserId().equals(viewer.getUserId());
        boolean completed = "COMPLETED".equals(o.getOrderStatus());
        boolean mine = list.stream().anyMatch(r -> r.getReviewer().getUserId().equals(viewer.getUserId()));
        String target = isBuyer ? o.getSeller().getFullName() : o.getBuyer().getFullName();
        return new ReviewPanel(completed, completed && (isBuyer || isSeller) && !mine, mine, target, list);
    }

    /** Điểm trung bình và số đánh giá mà một người dùng nhận được. */
    @Transactional(readOnly = true)
    public RatingSummary summaryOf(Long userId) {
        List<Object[]> rows = reviews.stats(userId);
        if (rows.isEmpty()) return new RatingSummary(0, 0);
        Object[] row = rows.get(0);
        double avg = row[0] == null ? 0 : ((Number) row[0]).doubleValue();
        long count = row[1] == null ? 0 : ((Number) row[1]).longValue();
        return new RatingSummary(avg, count);
    }

    /** Các đánh giá về chủ tin dành cho sản phẩm này (từ người mua, người thuê). */
    @Transactional(readOnly = true)
    public List<Review> forProduct(Long productId, Long ownerId) {
        return reviews.findByOrderItem_Product_ProductIdAndReviewee_UserIdOrderByCreatedAtDesc(productId, ownerId);
    }

    public static class ReviewPanel {
        private final boolean completed;
        private final boolean canReview;
        private final boolean reviewedByMe;
        private final String targetName;
        private final List<Review> reviews;

        public ReviewPanel(boolean completed, boolean canReview, boolean reviewedByMe, String targetName, List<Review> reviews) {
            this.completed = completed;
            this.canReview = canReview;
            this.reviewedByMe = reviewedByMe;
            this.targetName = targetName;
            this.reviews = reviews;
        }

        public boolean isCompleted() { return completed; }
        public boolean isCanReview() { return canReview; }
        public boolean isReviewedByMe() { return reviewedByMe; }
        public String getTargetName() { return targetName; }
        public List<Review> getReviews() { return reviews; }
    }

    public static class RatingSummary {
        private final double average;
        private final long count;

        public RatingSummary(double average, long count) {
            this.average = average;
            this.count = count;
        }

        public double getAverage() { return average; }
        public long getCount() { return count; }
        public String getAverageText() { return String.format(Locale.ROOT, "%.1f", average); }
    }
}
